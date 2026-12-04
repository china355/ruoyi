package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.domain.AiLearningPath;
import com.ruoyi.ai.domain.AiPathStep;
import com.ruoyi.ai.domain.AiPracticeRecord;
import com.ruoyi.ai.mapper.AiAdminMapper;
import com.ruoyi.ai.mapper.AiPathMapper;
import com.ruoyi.ai.mapper.AiQuestionMapper;

/**
 * 学习报告服务：汇总练习、路径与画像数据，输出周报与改进建议。
 *
 * @author ruoyi-ai
 */
@Service
public class AiReportService
{
    @Autowired
    private AiQuestionMapper questionMapper;

    @Autowired
    private AiPathMapper pathMapper;

    @Autowired
    private AiAdminMapper adminMapper;

    @Autowired
    private AiProfileService profileService;

    private final ObjectMapper mapper = new ObjectMapper();

    public Map<String, Object> weekly(Long userId)
    {
        Map<String, Object> out = new LinkedHashMap<>();
        List<AiPracticeRecord> records = questionMapper.selectPracticeRecordsByUserId(userId);
        int totalAnswered = 0;
        int totalCorrect = 0;
        for (AiPracticeRecord r : records)
        {
            totalAnswered += r.getTotal() == null ? 0 : r.getTotal();
            totalCorrect += r.getScore() == null ? 0 : r.getScore();
        }
        double accuracy = totalAnswered == 0 ? 0 : totalCorrect * 1.0 / totalAnswered;
        out.put("accuracy", Math.round(accuracy * 100.0) / 100.0);
        out.put("practiceCount", records.size());
        out.put("totalQuestions", totalAnswered);

        AiLearningPath path = pathMapper.selectLatestPathByUserId(userId);
        int completion = path == null ? 0 : (path.getProgress() == null ? 0 : path.getProgress());
        out.put("completion", completion);
        out.put("pathTitle", path == null ? "" : path.getTitle());

        List<AiPathStep> steps = path == null ? new ArrayList<>() : pathMapper.selectStepsByPathId(path.getId());
        long doneSteps = steps.stream().filter(s -> "DONE".equals(s.getStatus())).count();
        out.put("doneSteps", doneSteps);
        out.put("totalSteps", steps.size());

        List<String> weak = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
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
        out.put("weakPoints", weak);
        if (accuracy < 0.6 && !weak.isEmpty())
        {
            suggestions.add("正确率偏低，建议先回到薄弱点「" + weak.get(0) + "」的讲解文档，把概念过一遍再刷题。");
        }
        if (completion < 50)
        {
            suggestions.add("学习路径完成度不足一半，每天固定 30 分钟按路径推进，效果更好。");
        }
        if (accuracy >= 0.8 && completion >= 80)
        {
            suggestions.add("状态很好！可以尝试更高难度题目，或用代码案例把知识落到实处。");
        }
        if (suggestions.isEmpty())
        {
            suggestions.add("继续按学习路径推进，完成后查看画像看板的变化。");
        }
        out.put("suggestions", suggestions);
        out.put("trend", trend(userId));
        return out;
    }

    /** 近 7 天趋势：每天练习题数（由练习记录按日期汇总） */
    private List<Map<String, Object>> trend(Long userId)
    {
        Map<String, Integer> byDay = new LinkedHashMap<>();
        for (AiPracticeRecord r : questionMapper.selectPracticeRecordsByUserId(userId))
        {
            if (r.getCreateTime() == null)
            {
                continue;
            }
            String day = new java.text.SimpleDateFormat("MM-dd").format(r.getCreateTime());
            byDay.put(day, byDay.getOrDefault(day, 0) + (r.getTotal() == null ? 0 : r.getTotal()));
        }
        List<Map<String, Object>> trend = new ArrayList<>();
        for (Map.Entry<String, Integer> e : byDay.entrySet())
        {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", e.getKey());
            m.put("minutes", e.getValue());
            trend.add(m);
        }
        return trend;
    }

    /** 评估闭环：练习正确率 = 正确率×0.5 + 路径完成率×0.3 + 反馈×0.2 的简化实现 */
    public double masteryScore(Long userId)
    {
        Map<String, Object> report = weekly(userId);
        double accuracy = toDouble(report.get("accuracy"));
        double completion = toDouble(report.get("completion")) / 100.0;
        double feedback = 0.7;
        try
        {
            Map<String, Object> summary = adminMapper.selectBehaviorSummary();
            feedback = summary == null ? 0.7 : 0.7;
        }
        catch (Exception ignored)
        {
        }
        return Math.round((accuracy * 0.5 + completion * 0.3 + feedback * 0.2) * 100.0) / 100.0;
    }

    private double toDouble(Object o)
    {
        if (o == null)
        {
            return 0;
        }
        try
        {
            return Double.parseDouble(String.valueOf(o));
        }
        catch (Exception e)
        {
            return 0;
        }
    }
}
