package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.domain.AiKnowledgePoint;
import com.ruoyi.ai.domain.AiLearningPath;
import com.ruoyi.ai.domain.AiPathStep;
import com.ruoyi.ai.domain.AiResource;
import com.ruoyi.ai.mapper.AiAdminMapper;
import com.ruoyi.ai.mapper.AiKnowledgeMapper;
import com.ruoyi.ai.mapper.AiPathMapper;
import com.ruoyi.ai.mapper.AiTaskMapper;

/**
 * 学习路径与推送服务。
 *
 * @author ruoyi-ai
 */
@Service
public class AiPathService
{
    @Autowired
    private AiPathMapper pathMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiTaskMapper taskMapper;

    @Autowired
    private AiAdminMapper adminMapper;

    @Autowired
    private AiProfileService profileService;

    @Autowired
    private AiLlmService llmService;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 生成学习路径：规划 Agent 编排，失败时按知识点顺序兜底 */
    public Long generatePath(Long userId, String loginName, List<Long> pointIds)
    {
        if (pointIds == null || pointIds.isEmpty())
        {
            throw new RuntimeException("请选择知识点");
        }
        List<AiKnowledgePoint> points = knowledgeMapper.selectPointsByIds(pointIds);
        StringBuilder names = new StringBuilder();
        for (AiKnowledgePoint p : points)
        {
            if (names.length() > 0)
            {
                names.append("、");
            }
            names.append(p.getName());
        }
        List<Map<String, Object>> steps = planSteps(userId, names.toString(), points);
        AiLearningPath path = new AiLearningPath();
        path.setUserId(userId);
        path.setTitle("个性化学习路径 · " + names);
        path.setProgress(0);
        path.setCreateBy(loginName);
        pathMapper.insertPath(path);
        int order = 1;
        for (Map<String, Object> s : steps)
        {
            AiPathStep step = new AiPathStep();
            step.setPathId(path.getId());
            step.setTitle(String.valueOf(s.getOrDefault("title", "")));
            Object pid = s.get("pointId");
            step.setPointId(pid == null ? null : Long.valueOf(String.valueOf(pid)));
            step.setOrderNum(order++);
            step.setStatus("TODO");
            pathMapper.insertStep(step);
        }
        return path.getId();
    }

    /** 当前路径（含步骤与知识点名） */
    public Map<String, Object> currentPath(Long userId)
    {
        AiLearningPath path = pathMapper.selectLatestPathByUserId(userId);
        if (path == null)
        {
            return null;
        }
        List<AiPathStep> steps = pathMapper.selectStepsByPathId(path.getId());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("pathId", path.getId());
        out.put("title", path.getTitle());
        out.put("progress", path.getProgress());
        out.put("steps", steps);
        return out;
    }

    /** 步骤完成打勾：重算路径进度并记录行为 */
    public void completeStep(Long userId, Long stepId)
    {
        AiPathStep step = pathMapper.selectStepById(stepId);
        if (step == null)
        {
            throw new RuntimeException("步骤不存在");
        }
        AiLearningPath path = pathMapper.selectLatestPathByUserId(userId);
        if (path == null || !path.getId().equals(step.getPathId()))
        {
            throw new RuntimeException("无权操作该步骤");
        }
        step.setStatus("DONE");
        pathMapper.updateStep(step);
        List<AiPathStep> steps = pathMapper.selectStepsByPathId(path.getId());
        long done = steps.stream().filter(s -> "DONE".equals(s.getStatus())).count();
        int progress = steps.isEmpty() ? 0 : (int) Math.round(done * 100.0 / steps.size());
        path.setProgress(progress);
        pathMapper.updatePath(path);
        try
        {
            adminMapper.insertBehaviorLog(userId, "COMPLETE", step.getResourceId(), 0);
        }
        catch (Exception ignored)
        {
        }
        profileService.refreshBehavior(userId);
    }

    /** 个性化推送：薄弱点优先，其次按路径知识点 */
    public List<Map<String, Object>> recommend(Long userId)
    {
        List<Map<String, Object>> out = new ArrayList<>();
        List<String> weak = weakPoints(userId);
        for (String weakName : weak)
        {
            List<AiKnowledgePoint> pts = knowledgeMapper.selectPointList(pointQuery(weakName));
            for (AiKnowledgePoint p : pts)
            {
                for (AiResource r : taskMapper.selectPublishedByPointId(p.getId()))
                {
                    out.add(card(r, "你的薄弱点：" + weakName));
                    if (out.size() >= 8)
                    {
                        return out;
                    }
                }
            }
        }
        if (out.isEmpty())
        {
            Map<String, Object> current = currentPath(userId);
            if (current != null)
            {
                @SuppressWarnings("unchecked")
                List<AiPathStep> steps = (List<AiPathStep>) current.get("steps");
                for (AiPathStep s : steps)
                {
                    if (s.getPointId() == null)
                    {
                        continue;
                    }
                    for (AiResource r : taskMapper.selectPublishedByPointId(s.getPointId()))
                    {
                        out.add(card(r, "按你的学习路径推荐"));
                        if (out.size() >= 8)
                        {
                            return out;
                        }
                    }
                }
            }
        }
        return out;
    }

    private Map<String, Object> card(AiResource r, String reason)
    {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("resourceId", r.getId());
        m.put("resourceType", r.getResourceType());
        m.put("title", r.getTitle());
        m.put("reason", reason);
        m.put("pointName", r.getPointName());
        return m;
    }

    private AiKnowledgePoint pointQuery(String name)
    {
        AiKnowledgePoint q = new AiKnowledgePoint();
        q.setName(name);
        return q;
    }

    private List<String> weakPoints(Long userId)
    {
        List<String> weak = new ArrayList<>();
        try
        {
            JsonNode root = mapper.readTree(profileService.getProfileJson(userId));
            JsonNode arr = root.path("weakPoints");
            if (arr.isArray())
            {
                for (JsonNode n : arr)
                {
                    weak.add(n.asText());
                }
            }
        }
        catch (Exception ignored)
        {
        }
        return weak;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> planSteps(Long userId, String names, List<AiKnowledgePoint> points)
    {
        try
        {
            Map<String, String> vars = new HashMap<>();
            vars.put("profile", profileService.getProfileJson(userId));
            vars.put("input", names);
            String raw = llmService.callAgent("planner", vars, "请输出学习步骤 JSON 数组。", true, "planner", userId);
            JsonNode arr = mapper.readTree(stripFences(raw));
            List<Map<String, Object>> steps = new ArrayList<>();
            if (arr.isArray())
            {
                Map<String, Long> byName = new HashMap<>();
                for (AiKnowledgePoint p : points)
                {
                    byName.put(p.getName(), p.getId());
                }
                int order = 1;
                for (JsonNode n : arr)
                {
                    Map<String, Object> s = new HashMap<>();
                    s.put("title", n.path("title").asText(""));
                    String pn = n.path("pointName").asText("");
                    s.put("pointId", byName.get(pn));
                    s.put("orderNum", order++);
                    steps.add(s);
                }
            }
            if (!steps.isEmpty())
            {
                return steps;
            }
        }
        catch (Exception ignored)
        {
            // 规划失败时兜底为顺序步骤
        }
        List<Map<String, Object>> fallback = new ArrayList<>();
        for (AiKnowledgePoint p : points)
        {
            Map<String, Object> s = new HashMap<>();
            s.put("title", "学习：" + p.getName());
            s.put("pointId", p.getId());
            fallback.add(s);
        }
        return fallback;
    }

    private String stripFences(String raw)
    {
        if (raw == null)
        {
            return "[]";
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
}
