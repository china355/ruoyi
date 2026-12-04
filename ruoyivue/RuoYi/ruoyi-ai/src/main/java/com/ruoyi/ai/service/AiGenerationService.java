package com.ruoyi.ai.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.domain.AiGenerateTask;
import com.ruoyi.ai.domain.AiKnowledgePoint;
import com.ruoyi.ai.domain.AiQuestion;
import com.ruoyi.ai.domain.AiResource;
import com.ruoyi.ai.mapper.AiKnowledgeMapper;
import com.ruoyi.ai.mapper.AiQuestionMapper;
import com.ruoyi.ai.mapper.AiTaskMapper;

/**
 * 资源生成服务：任务状态机 + 多智能体编排（生成 Agent → 审核 Agent → 入库待人工审核）。
 * 状态流转：PENDING → RUNNING → REVIEWING → SUCCESS（人工通过）/ REJECTED（人工驳回）/ FAILED（生成失败）。
 *
 * @author ruoyi-ai
 */
@Service
public class AiGenerationService
{
    @Autowired
    private AiTaskMapper taskMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiQuestionMapper questionMapper;

    @Autowired
    private AiLlmService llmService;

    @Autowired
    private AiProfileService profileService;

    @Autowired
    @Qualifier("aiTaskExecutor")
    private Executor taskExecutor;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 资源类型 → Agent 编码 */
    private static final Map<String, String> AGENT_BY_TYPE = new HashMap<>();

    /** 资源类型 → 标题后缀 */
    private static final Map<String, String> TITLE_BY_TYPE = new HashMap<>();

    static
    {
        AGENT_BY_TYPE.put("DOC", "doc");
        AGENT_BY_TYPE.put("MINDMAP", "mindmap");
        AGENT_BY_TYPE.put("QUIZ", "quiz");
        AGENT_BY_TYPE.put("READING", "reading");
        AGENT_BY_TYPE.put("SCRIPT", "script");
        AGENT_BY_TYPE.put("CODE", "code");
        TITLE_BY_TYPE.put("DOC", "课程讲解文档");
        TITLE_BY_TYPE.put("MINDMAP", "知识点思维导图");
        TITLE_BY_TYPE.put("QUIZ", "练习题库");
        TITLE_BY_TYPE.put("READING", "拓展阅读材料");
        TITLE_BY_TYPE.put("SCRIPT", "教学视频脚本");
        TITLE_BY_TYPE.put("CODE", "代码实操案例");
    }

    /** 下单：建任务并异步执行 */
    public Long createTask(Long userId, String loginName, String resourceType, Long pointId, Integer difficulty, String remark)
    {
        AiKnowledgePoint point = knowledgeMapper.selectPointById(pointId);
        if (point == null)
        {
            throw new RuntimeException("知识点不存在");
        }
        if (!AGENT_BY_TYPE.containsKey(resourceType))
        {
            throw new RuntimeException("不支持的资源类型：" + resourceType);
        }
        AiGenerateTask task = new AiGenerateTask();
        task.setUserId(userId);
        task.setResourceType(resourceType);
        task.setPointId(pointId);
        task.setDifficulty(difficulty == null ? 1 : difficulty);
        task.setParamJson(remark == null ? "" : remark);
        task.setStatus("PENDING");
        task.setProgress(0);
        task.setRetryCount(0);
        task.setCreateBy(loginName);
        taskMapper.insertTask(task);
        submit(task.getId());
        return task.getId();
    }

    /** 失败任务重新下单执行 */
    public void retryTask(Long taskId)
    {
        AiGenerateTask task = taskMapper.selectTaskById(taskId);
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        task.setStatus("PENDING");
        task.setProgress(0);
        task.setErrorMsg("");
        task.setRetryCount((task.getRetryCount() == null ? 0 : task.getRetryCount()) + 1);
        taskMapper.updateTask(task);
        submit(taskId);
    }

    private void submit(Long taskId)
    {
        taskExecutor.execute(() ->
        {
            try
            {
                execute(taskId);
            }
            catch (Exception e)
            {
                markFailed(taskId, truncate(e.getMessage(), 400));
            }
        });
    }

    private void execute(Long taskId)
    {
        AiGenerateTask task = taskMapper.selectTaskById(taskId);
        if (task == null)
        {
            return;
        }
        updateProgress(task, "RUNNING", 10, null);
        AiKnowledgePoint point = knowledgeMapper.selectPointById(task.getPointId());
        String pointName = point == null ? "" : point.getName();
        Map<String, String> vars = new HashMap<>();
        vars.put("point", pointName);
        vars.put("profile", profileService.getProfileJson(task.getUserId()));
        vars.put("difficulty", String.valueOf(task.getDifficulty()));
        String agentCode = AGENT_BY_TYPE.get(task.getResourceType());
        boolean jsonMode = !"DOC".equals(task.getResourceType());
        String raw = llmService.callAgent(agentCode, vars, "请按要求生成，只输出" + (jsonMode ? "合法 JSON。" : "正文。"),
                jsonMode, agentCode, task.getUserId());
        updateProgress(task, "RUNNING", 50, null);
        String content = normalizeContent(task.getResourceType(), raw);
        // 审核 Agent 自检：不通过则失败（管理员可在任务监控中重试）
        if (!reviewPassed(content))
        {
            markFailed(taskId, "内容未通过智能体自检，请重试");
            return;
        }
        updateProgress(task, "RUNNING", 80, null);
        AiResource resource = new AiResource();
        resource.setTaskId(task.getId());
        resource.setUserId(task.getUserId());
        resource.setResourceType(task.getResourceType());
        resource.setPointId(task.getPointId());
        resource.setTitle(pointName + " · " + TITLE_BY_TYPE.get(task.getResourceType()));
        resource.setContent(content);
        resource.setAuditStatus("PENDING");
        resource.setPublishStatus("0");
        resource.setCreateBy(task.getCreateBy());
        taskMapper.insertResource(resource);
        if ("QUIZ".equals(task.getResourceType()))
        {
            saveQuizQuestions(task, content);
        }
        task.setResourceId(resource.getId());
        updateProgress(task, "REVIEWING", 100, null);
        task.setResourceId(resource.getId());
        taskMapper.updateTask(task);
    }

    /** 审核 Agent 自检：解析 passed 字段；解析失败视为通过（不阻塞人工审核） */
    private boolean reviewPassed(String content)
    {
        try
        {
            Map<String, String> vars = new HashMap<>();
            vars.put("input", content.length() > 4000 ? content.substring(0, 4000) : content);
            String raw = llmService.callAgent("reviewer", vars, "请审核，只输出 JSON。", true, "reviewer", null);
            JsonNode node = mapper.readTree(stripFences(raw));
            return node.path("passed").asBoolean(true);
        }
        catch (Exception e)
        {
            return true;
        }
    }

    /** 内容归一化：JSON 类校验可解析（失败则重试一次修复），DOC 类包成 {"markdown": ...} */
    private String normalizeContent(String resourceType, String raw)
    {
        String text = stripFences(raw);
        if ("DOC".equals(resourceType))
        {
            try
            {
                Map<String, String> wrap = new HashMap<>();
                wrap.put("markdown", raw.trim());
                return mapper.writeValueAsString(wrap);
            }
            catch (Exception e)
            {
                return "{\"markdown\":\"\"}";
            }
        }
        try
        {
            mapper.readTree(text);
            return text;
        }
        catch (Exception e)
        {
            // 修复重试一次：要求模型只输出合法 JSON
            Map<String, String> vars = new HashMap<>();
            vars.put("input", text);
            String fixed = llmService.callAgent("reviewer", vars, "以下内容不是合法 JSON，请原样修正为合法 JSON，只输出 JSON：", true, "reviewer", null);
            String fixedText = stripFences(fixed);
            try
            {
                mapper.readTree(fixedText);
                return fixedText;
            }
            catch (Exception ex)
            {
                throw new RuntimeException("模型输出不是合法 JSON，生成失败");
            }
        }
    }

    /** 生成的题库同步写入题库表，供练习组卷使用 */
    private void saveQuizQuestions(AiGenerateTask task, String content)
    {
        try
        {
            JsonNode root = mapper.readTree(content);
            JsonNode questions = root.path("questions");
            if (!questions.isArray())
            {
                return;
            }
            for (JsonNode q : questions)
            {
                AiQuestion question = new AiQuestion();
                question.setPointId(task.getPointId());
                question.setType(q.path("type").asText("choice"));
                question.setStem(q.path("stem").asText(""));
                List<String> options = mapper.convertValue(q.path("options"),
                        mapper.getTypeFactory().constructCollectionType(List.class, String.class));
                question.setOptionsJson(options == null ? "[]" : mapper.writeValueAsString(options));
                question.setAnswer(q.path("answer").asText(""));
                question.setAnalysis(q.path("analysis").asText(""));
                question.setDifficulty(q.path("difficulty").asInt(task.getDifficulty()));
                question.setCreateBy(task.getCreateBy());
                questionMapper.insertQuestion(question);
            }
        }
        catch (Exception ignored)
        {
            // 题目落库失败不影响资源本身
        }
    }

    private void updateProgress(AiGenerateTask task, String status, int progress, String errorMsg)
    {
        task.setStatus(status);
        task.setProgress(progress);
        if (errorMsg != null)
        {
            task.setErrorMsg(errorMsg);
        }
        taskMapper.updateTask(task);
    }

    private void markFailed(Long taskId, String reason)
    {
        AiGenerateTask task = taskMapper.selectTaskById(taskId);
        if (task == null)
        {
            return;
        }
        task.setStatus("FAILED");
        task.setErrorMsg(reason);
        taskMapper.updateTask(task);
    }

    private String stripFences(String raw)
    {
        if (raw == null)
        {
            return "";
        }
        String s = raw.trim();
        if (s.startsWith("```"))
        {
            int first = s.indexOf('\n');
            int last = s.lastIndexOf("```");
            if (first > 0 && last > first)
            {
                s = s.substring(first + 1, last).trim();
            }
        }
        return s;
    }

    private String truncate(String s, int max)
    {
        if (s == null)
        {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
