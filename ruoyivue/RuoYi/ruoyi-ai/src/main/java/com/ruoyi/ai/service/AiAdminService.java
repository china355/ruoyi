package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.config.AiProperties;
import com.ruoyi.ai.domain.AiAgentConfig;
import com.ruoyi.ai.domain.AiGenerateTask;
import com.ruoyi.ai.domain.AiKnowledgeChapter;
import com.ruoyi.ai.domain.AiKnowledgeCourse;
import com.ruoyi.ai.domain.AiKnowledgeDoc;
import com.ruoyi.ai.domain.AiKnowledgePoint;
import com.ruoyi.ai.domain.AiModelConfig;
import com.ruoyi.ai.domain.AiPathTemplate;
import com.ruoyi.ai.domain.AiPromptTemplate;
import com.ruoyi.ai.domain.AiQuestion;
import com.ruoyi.ai.domain.AiResource;
import com.ruoyi.ai.mapper.AiAdminMapper;
import com.ruoyi.ai.mapper.AiKnowledgeMapper;
import com.ruoyi.ai.mapper.AiPathTemplateMapper;
import com.ruoyi.ai.mapper.AiQuestionMapper;
import com.ruoyi.ai.mapper.AiTaskMapper;

/**
 * 后台管理服务：智能体 / 提示词 / 模型参数 / 知识库 / 审核 / 题库 / 统计。
 * 密钥永不经此服务输出：secret-status 只返回是否已配置。
 *
 * @author ruoyi-ai
 */
@Service
public class AiAdminService
{
    @Autowired
    private AiAdminMapper adminMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiTaskMapper taskMapper;

    @Autowired
    private AiQuestionMapper questionMapper;

    @Autowired
    private AiPathTemplateMapper templateMapper;

    @Autowired
    private AiLlmService llmService;

    @Autowired
    private AiProperties properties;

    @Autowired
    private AiGenerationService generationService;

    private final ObjectMapper mapper = new ObjectMapper();

    // ---------- 智能体 ----------

    public List<AiAgentConfig> agentList(AiAgentConfig q)
    {
        return adminMapper.selectAgentList(q);
    }

    public AiAgentConfig agentGet(Long id)
    {
        return adminMapper.selectAgentById(id);
    }

    public void agentAdd(AiAgentConfig c, String loginName)
    {
        c.setEnabled(normalizeEnabled(c.getEnabled()));
        c.setCreateBy(loginName);
        adminMapper.insertAgent(c);
    }

    public void agentUpdate(AiAgentConfig c)
    {
        c.setEnabled(normalizeEnabled(c.getEnabled()));
        adminMapper.updateAgent(c);
    }

    public void agentDelete(Long id)
    {
        adminMapper.deleteAgentById(id);
    }

    /** 前端传布尔或 "1"/"0"，统一归一为 "1"/"0" */
    private String normalizeEnabled(String v)
    {
        if (v == null)
        {
            return "1";
        }
        String s = v.trim();
        if ("1".equals(s) || "true".equalsIgnoreCase(s))
        {
            return "1";
        }
        return "0";
    }

    /** 供 Controller 把实体转为前端需要的布尔 enabled */
    public Map<String, Object> agentView(AiAgentConfig c)
    {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("agentCode", c.getAgentCode());
        m.put("agentName", c.getAgentName());
        m.put("duty", c.getDuty());
        m.put("enabled", "1".equals(c.getEnabled()));
        m.put("createTime", c.getCreateTime());
        return m;
    }

    public List<Map<String, Object>> agentViews(List<AiAgentConfig> list)
    {
        List<Map<String, Object>> out = new ArrayList<>();
        for (AiAgentConfig c : list)
        {
            out.add(agentView(c));
        }
        return out;
    }

    // ---------- 提示词 ----------

    public List<AiPromptTemplate> promptList(AiPromptTemplate q)
    {
        return adminMapper.selectPromptList(q);
    }

    public AiPromptTemplate promptGet(Long id)
    {
        return adminMapper.selectPromptById(id);
    }

    public void promptAdd(AiPromptTemplate t, String loginName)
    {
        if (t.getVersion() == null)
        {
            t.setVersion(1);
        }
        t.setCreateBy(loginName);
        adminMapper.insertPrompt(t);
    }

    public void promptUpdate(AiPromptTemplate t)
    {
        AiPromptTemplate old = adminMapper.selectPromptById(t.getId());
        if (old != null && t.getVersion() == null)
        {
            t.setVersion(old.getVersion() + 1);
        }
        adminMapper.updatePrompt(t);
    }

    public void promptDelete(Long id)
    {
        adminMapper.deletePromptById(id);
    }

    // ---------- 模型参数与密钥状态 ----------

    public AiModelConfig modelConfigGet()
    {
        AiModelConfig cfg = adminMapper.selectModelConfig();
        if (cfg == null)
        {
            cfg = new AiModelConfig();
            cfg.setModel(properties.getModel());
            cfg.setTemperature(java.math.BigDecimal.valueOf(properties.getTemperature()));
            cfg.setMaxTokens(properties.getMaxTokens());
            cfg.setTimeoutSeconds(properties.getTimeoutSeconds());
        }
        return cfg;
    }

    public void modelConfigUpdate(AiModelConfig cfg)
    {
        AiModelConfig old = adminMapper.selectModelConfig();
        if (old == null)
        {
            throw new RuntimeException("模型配置不存在，请先执行 ai_schema.sql 初始化数据");
        }
        cfg.setId(old.getId());
        adminMapper.updateModelConfig(cfg);
    }

    public Map<String, Object> secretStatus()
    {
        Map<String, Object> m = new HashMap<>();
        m.put("configured", llmService.isKeyConfigured());
        return m;
    }

    /** 学生提交资源反馈：记反馈并记行为日志（供评估回流） */
    public void submitFeedback(Long resourceId, Long userId, Integer rating, String comment)
    {
        com.ruoyi.ai.domain.AiFeedback f = new com.ruoyi.ai.domain.AiFeedback();
        f.setResourceId(resourceId);
        f.setUserId(userId);
        f.setRating(rating == null ? 5 : rating);
        f.setComment(comment == null ? "" : comment);
        adminMapper.insertFeedback(f);
        try
        {
            adminMapper.insertBehaviorLog(userId, "FEEDBACK", resourceId, 0);
        }
        catch (Exception ignored)
        {
        }
    }

    // ---------- 知识库 ----------

    public List<AiKnowledgeCourse> courseList(AiKnowledgeCourse q)
    {
        return knowledgeMapper.selectCourseList(q);
    }

    public void courseAdd(AiKnowledgeCourse c, String loginName)
    {
        c.setCreateBy(loginName);
        knowledgeMapper.insertCourse(c);
    }

    public void courseUpdate(AiKnowledgeCourse c)
    {
        knowledgeMapper.updateCourse(c);
    }

    public void courseDelete(Long id)
    {
        knowledgeMapper.deleteCourseById(id);
    }

    public List<AiKnowledgeChapter> chapterList(AiKnowledgeChapter q)
    {
        return knowledgeMapper.selectChapterList(q);
    }

    public void chapterAdd(AiKnowledgeChapter c, String loginName)
    {
        c.setCreateBy(loginName);
        knowledgeMapper.insertChapter(c);
    }

    public void chapterUpdate(AiKnowledgeChapter c)
    {
        knowledgeMapper.updateChapter(c);
    }

    public void chapterDelete(Long id)
    {
        knowledgeMapper.deleteChapterById(id);
    }

    public List<AiKnowledgePoint> pointList(AiKnowledgePoint q)
    {
        return knowledgeMapper.selectPointList(q);
    }

    public void pointAdd(AiKnowledgePoint p, String loginName)
    {
        p.setCreateBy(loginName);
        knowledgeMapper.insertPoint(p);
    }

    public void pointUpdate(AiKnowledgePoint p)
    {
        knowledgeMapper.updatePoint(p);
    }

    public void pointDelete(Long id)
    {
        knowledgeMapper.deletePointById(id);
    }

    public List<AiKnowledgeDoc> docList(AiKnowledgeDoc q)
    {
        return knowledgeMapper.selectDocList(q);
    }

    public void docAdd(AiKnowledgeDoc d, String loginName)
    {
        d.setCreateBy(loginName);
        knowledgeMapper.insertDoc(d);
    }

    public void docDelete(Long id)
    {
        knowledgeMapper.deleteDocById(id);
    }

    /** 课程树：课程 → 章节 → 知识点，节点含 id/label/children/parentId/sort/type */
    public List<Map<String, Object>> knowledgeTree()
    {
        List<Map<String, Object>> tree = new ArrayList<>();
        for (AiKnowledgeCourse course : knowledgeMapper.selectCourseList(new AiKnowledgeCourse()))
        {
            Map<String, Object> cNode = node(course.getId(), course.getName(), 0L, course.getSort(), "course");
            List<Map<String, Object>> chapters = new ArrayList<>();
            AiKnowledgeChapter cq = new AiKnowledgeChapter();
            cq.setCourseId(course.getId());
            for (AiKnowledgeChapter ch : knowledgeMapper.selectChapterList(cq))
            {
                Map<String, Object> chNode = node(ch.getId(), ch.getName(), course.getId(), ch.getSort(), "chapter");
                List<Map<String, Object>> points = new ArrayList<>();
                AiKnowledgePoint pq = new AiKnowledgePoint();
                pq.setChapterId(ch.getId());
                for (AiKnowledgePoint p : knowledgeMapper.selectPointList(pq))
                {
                    points.add(node(p.getId(), p.getName(), ch.getId(), p.getSort(), "point"));
                }
                chNode.put("children", points);
                chapters.add(chNode);
            }
            cNode.put("children", chapters);
            tree.add(cNode);
        }
        return tree;
    }

    private Map<String, Object> node(Long id, String label, Long parentId, Integer sort, String type)
    {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("label", label);
        m.put("parentId", parentId);
        m.put("sort", sort == null ? 0 : sort);
        m.put("type", type);
        m.put("children", new ArrayList<>());
        return m;
    }

    // ---------- 审核与资源 ----------

    public List<AiResource> auditList(AiResource q)
    {
        return taskMapper.selectAuditList(q);
    }

    public void approve(Long resourceId, String loginName)
    {
        AiResource r = taskMapper.selectResourceById(resourceId);
        if (r == null)
        {
            throw new RuntimeException("资源不存在");
        }
        r.setAuditStatus("APPROVED");
        r.setPublishStatus("1");
        r.setAuditReason("");
        r.setUpdateBy(loginName);
        taskMapper.updateResource(r);
        finishTask(r.getTaskId(), "SUCCESS");
    }

    public void reject(Long resourceId, String reason, String loginName)
    {
        AiResource r = taskMapper.selectResourceById(resourceId);
        if (r == null)
        {
            throw new RuntimeException("资源不存在");
        }
        r.setAuditStatus("REJECTED");
        r.setPublishStatus("0");
        r.setAuditReason(reason);
        r.setUpdateBy(loginName);
        taskMapper.updateResource(r);
        finishTask(r.getTaskId(), "REJECTED");
    }

    private void finishTask(Long taskId, String status)
    {
        if (taskId == null)
        {
            return;
        }
        AiGenerateTask task = taskMapper.selectTaskById(taskId);
        if (task != null)
        {
            task.setStatus(status);
            task.setProgress(100);
            taskMapper.updateTask(task);
        }
    }

    public List<AiResource> resourceList(AiResource q)
    {
        return taskMapper.selectResourceList(q);
    }

    public void resourceDelete(Long id)
    {
        taskMapper.deleteResourceById(id);
    }

    public void resourceOffline(Long id, String loginName)
    {
        AiResource r = taskMapper.selectResourceById(id);
        if (r == null)
        {
            throw new RuntimeException("资源不存在");
        }
        r.setPublishStatus("0");
        r.setUpdateBy(loginName);
        taskMapper.updateResource(r);
    }

    // ---------- 路径模板 ----------

    public List<AiPathTemplate> templateList(AiPathTemplate q)
    {
        List<AiPathTemplate> list = templateMapper.selectTemplateList(q);
        for (AiPathTemplate t : list)
        {
            t.setSteps(parseSteps(t.getStepsJson()));
        }
        return list;
    }

    public AiPathTemplate templateGet(Long id)
    {
        AiPathTemplate t = templateMapper.selectTemplateById(id);
        if (t != null)
        {
            t.setSteps(parseSteps(t.getStepsJson()));
        }
        return t;
    }

    public void templateAdd(AiPathTemplate t, String loginName)
    {
        t.setStepsJson(serializeSteps(t.getSteps()));
        t.setCreateBy(loginName);
        templateMapper.insertTemplate(t);
    }

    public void templateUpdate(AiPathTemplate t)
    {
        t.setStepsJson(serializeSteps(t.getSteps()));
        templateMapper.updateTemplate(t);
    }

    public void templateDelete(Long id)
    {
        templateMapper.deleteTemplateById(id);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseSteps(String json)
    {
        if (json == null || json.isBlank())
        {
            return new ArrayList<>();
        }
        try
        {
            return mapper.readValue(json, List.class);
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    private String serializeSteps(List<Map<String, Object>> steps)
    {
        if (steps == null)
        {
            return "[]";
        }
        try
        {
            return mapper.writeValueAsString(steps);
        }
        catch (Exception e)
        {
            return "[]";
        }
    }

    // ---------- 题库 ----------

    public List<AiQuestion> questionList(AiQuestion q)
    {
        List<AiQuestion> list = questionMapper.selectQuestionList(q);
        for (AiQuestion question : list)
        {
            fillOptions(question);
        }
        return list;
    }

    public AiQuestion questionGet(Long id)
    {
        AiQuestion q = questionMapper.selectQuestionById(id);
        if (q != null)
        {
            fillOptions(q);
        }
        return q;
    }

    public void questionAdd(AiQuestion q, String loginName)
    {
        normalizeOptions(q);
        q.setCreateBy(loginName);
        questionMapper.insertQuestion(q);
    }

    public void questionUpdate(AiQuestion q)
    {
        normalizeOptions(q);
        questionMapper.updateQuestion(q);
    }

    public void questionDelete(Long id)
    {
        questionMapper.deleteQuestionById(id);
    }

    public int questionImport(List<AiQuestion> list, String loginName)
    {
        int n = 0;
        for (AiQuestion q : list)
        {
            normalizeOptions(q);
            q.setCreateBy(loginName);
            questionMapper.insertQuestion(q);
            n++;
        }
        return n;
    }

    private void normalizeOptions(AiQuestion q)
    {
        try
        {
            if (q.getOptions() != null)
            {
                q.setOptionsJson(mapper.writeValueAsString(q.getOptions()));
            }
            else if (q.getOptionsJson() == null)
            {
                q.setOptionsJson("[]");
            }
        }
        catch (Exception e)
        {
            q.setOptionsJson("[]");
        }
    }

    private void fillOptions(AiQuestion q)
    {
        try
        {
            q.setOptions(mapper.readValue(q.getOptionsJson() == null ? "[]" : q.getOptionsJson(), List.class));
        }
        catch (Exception e)
        {
            q.setOptions(new ArrayList<>());
        }
    }

    // ---------- 任务监控与统计 ----------

    public AiGenerateTask taskGet(Long id)
    {
        return taskMapper.selectTaskById(id);
    }

    public AiResource resourceGet(Long id)
    {
        return taskMapper.selectResourceById(id);
    }

    public List<AiGenerateTask> taskMonitorList(AiGenerateTask q)
    {
        return taskMapper.selectTaskList(q);
    }

    public void taskRetry(Long taskId)
    {
        generationService.retryTask(taskId);
    }

    public Map<String, Object> dashboard()
    {
        Map<String, Object> counts = adminMapper.selectDashboardCounts();
        return counts == null ? new HashMap<>() : counts;
    }

    public Map<String, Object> behavior()
    {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> summary = adminMapper.selectBehaviorSummary();
        if (summary != null)
        {
            out.putAll(summary);
        }
        out.put("weakPoints", adminMapper.selectWeakPointStats());
        out.put("trend", adminMapper.selectDailyTrend());
        return out;
    }

    public Map<String, Object> apiStatsSummary()
    {
        Map<String, Object> s = adminMapper.selectApiCallSummary();
        return s == null ? new HashMap<>() : s;
    }

    public List<com.ruoyi.ai.domain.AiApiCallLog> apiLogList(com.ruoyi.ai.domain.AiApiCallLog query)
    {
        return adminMapper.selectApiCallLogList(query);
    }
}
