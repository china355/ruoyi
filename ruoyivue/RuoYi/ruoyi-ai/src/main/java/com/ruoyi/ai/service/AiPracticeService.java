package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.domain.AiKnowledgePoint;
import com.ruoyi.ai.domain.AiMistake;
import com.ruoyi.ai.domain.AiPracticeRecord;
import com.ruoyi.ai.domain.AiQuestion;
import com.ruoyi.ai.mapper.AiKnowledgeMapper;
import com.ruoyi.ai.mapper.AiQuestionMapper;

/**
 * 练习与错题服务：组卷（题库不足时调用出题 Agent 补题）、自动判题、错题本。
 * 简答题不自动判分，只展示参考答案；得分按客观题计算。
 *
 * @author ruoyi-ai
 */
@Service
public class AiPracticeService
{
    @Autowired
    private AiQuestionMapper questionMapper;

    @Autowired
    private AiKnowledgeMapper knowledgeMapper;

    @Autowired
    private AiLlmService llmService;

    @Autowired
    private AiProfileService profileService;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 组卷：返回 paperId 与不含答案的题目 */
    public Map<String, Object> generatePaper(Long userId, List<Long> pointIds, int count, Integer difficulty)
    {
        if (pointIds == null || pointIds.isEmpty())
        {
            throw new RuntimeException("请选择知识点");
        }
        List<AiQuestion> questions = questionMapper.selectRandomByPoints(pointIds, difficulty, count);
        if (questions.size() < count)
        {
            replenish(pointIds, count - questions.size(), difficulty, userId);
            questions = questionMapper.selectRandomByPoints(pointIds, difficulty, count);
        }
        String paperId = UUID.randomUUID().toString();
        List<Map<String, Object>> items = new ArrayList<>();
        for (AiQuestion q : questions)
        {
            items.add(publicView(q));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("paperId", paperId);
        out.put("questions", items);
        return out;
    }

    /** 交卷判题：客观题自动判分，错题入错题本 */
    public Map<String, Object> submit(Long userId, String loginName, String paperId, List<Map<String, String>> answers)
    {
        int score = 0;
        int total = 0;
        List<Map<String, Object>> details = new ArrayList<>();
        for (Map<String, String> a : answers)
        {
            Long qid;
            try
            {
                qid = Long.valueOf(String.valueOf(a.get("questionId")));
            }
            catch (Exception e)
            {
                continue;
            }
            AiQuestion q = questionMapper.selectQuestionById(qid);
            if (q == null)
            {
                continue;
            }
            String userAnswer = a.get("answer") == null ? "" : a.get("answer").trim();
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("questionId", q.getId());
            d.put("stem", q.getStem());
            d.put("type", q.getType());
            d.put("userAnswer", userAnswer);
            d.put("answer", q.getAnswer());
            d.put("analysis", q.getAnalysis());
            if ("qa".equals(q.getType()))
            {
                d.put("correct", null);
            }
            else
            {
                total++;
                boolean correct = userAnswer.equalsIgnoreCase(q.getAnswer() == null ? "" : q.getAnswer().trim());
                if (correct)
                {
                    score++;
                }
                else
                {
                    addMistake(userId, q.getId());
                }
                d.put("correct", correct);
            }
            details.add(d);
        }
        AiPracticeRecord record = new AiPracticeRecord();
        record.setUserId(userId);
        record.setPaperId(paperId);
        record.setScore(score);
        record.setTotal(total);
        try
        {
            record.setDetailJson(mapper.writeValueAsString(details));
        }
        catch (Exception e)
        {
            record.setDetailJson("[]");
        }
        questionMapper.insertPracticeRecord(record);
        profileService.refreshBehavior(userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("score", score);
        out.put("total", total);
        out.put("details", details);
        return out;
    }

    /** 错题本列表（题目含选项数组，不含答案） */
    public List<Map<String, Object>> mistakes(Long userId, Long pointId)
    {
        AiMistake query = new AiMistake();
        query.setUserId(userId);
        List<AiMistake> list = questionMapper.selectMistakeList(query);
        List<Map<String, Object>> out = new ArrayList<>();
        for (AiMistake m : list)
        {
            if (pointId != null && m.getQuestion() != null && !pointId.equals(m.getQuestion().getPointId()))
            {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", m.getId());
            item.put("questionId", m.getQuestionId());
            item.put("status", m.getStatus());
            item.put("createTime", m.getCreateTime());
            if (m.getQuestion() != null)
            {
                item.put("question", publicView(m.getQuestion()));
            }
            out.add(item);
        }
        return out;
    }

    /** 错题重练：返回不含答案的题目 */
    public Map<String, Object> retryMistake(Long userId, Long mistakeId)
    {
        AiMistake m = questionMapper.selectMistakeById(mistakeId);
        if (m == null || !userId.equals(m.getUserId()))
        {
            throw new RuntimeException("错题不存在");
        }
        AiQuestion q = questionMapper.selectQuestionById(m.getQuestionId());
        if (q == null)
        {
            throw new RuntimeException("题目不存在");
        }
        return publicView(q);
    }

    /** 错题标记为已掌握 */
    public void markMistakeDone(Long userId, Long mistakeId)
    {
        AiMistake m = questionMapper.selectMistakeById(mistakeId);
        if (m == null || !userId.equals(m.getUserId()))
        {
            throw new RuntimeException("错题不存在");
        }
        m.setStatus("DONE");
        questionMapper.updateMistake(m);
    }

    /** 题目公开视图：不含答案与解析，选项解析为数组 */
    public Map<String, Object> publicView(AiQuestion q)
    {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("questionId", q.getId());
        v.put("id", q.getId());
        v.put("pointId", q.getPointId());
        v.put("pointName", q.getPointName());
        v.put("type", q.getType());
        v.put("stem", q.getStem());
        v.put("difficulty", q.getDifficulty());
        try
        {
            v.put("options", mapper.readTree(q.getOptionsJson() == null ? "[]" : q.getOptionsJson()));
        }
        catch (Exception e)
        {
            v.put("options", new ArrayList<>());
        }
        return v;
    }

    private void addMistake(Long userId, Long questionId)
    {
        AiMistake query = new AiMistake();
        query.setUserId(userId);
        for (AiMistake m : questionMapper.selectMistakeList(query))
        {
            if (questionId.equals(m.getQuestionId()) && "TODO".equals(m.getStatus()))
            {
                return;
            }
        }
        AiMistake m = new AiMistake();
        m.setUserId(userId);
        m.setQuestionId(questionId);
        m.setStatus("TODO");
        questionMapper.insertMistake(m);
    }

    /** 题库不足时调用出题 Agent 补题并入库 */
    private void replenish(List<Long> pointIds, int need, Integer difficulty, Long userId)
    {
        try
        {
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
            Map<String, String> vars = new HashMap<>();
            vars.put("point", names.toString());
            vars.put("profile", profileService.getProfileJson(userId));
            vars.put("difficulty", String.valueOf(difficulty == null ? 1 : difficulty));
            String raw = llmService.callAgent("quiz", vars, "请生成 " + need + " 道题，只输出 JSON。", true, "quiz", userId);
            JsonNode root = mapper.readTree(stripFences(raw));
            JsonNode questions = root.path("questions");
            if (!questions.isArray())
            {
                return;
            }
            Long pointId = pointIds.get(0);
            for (JsonNode n : questions)
            {
                AiQuestion q = new AiQuestion();
                q.setPointId(pointId);
                q.setType(n.path("type").asText("choice"));
                q.setStem(n.path("stem").asText(""));
                q.setOptionsJson(mapper.writeValueAsString(n.path("options")));
                q.setAnswer(n.path("answer").asText(""));
                q.setAnalysis(n.path("analysis").asText(""));
                q.setDifficulty(n.path("difficulty").asInt(difficulty == null ? 1 : difficulty));
                questionMapper.insertQuestion(q);
            }
        }
        catch (Exception ignored)
        {
            // 补题失败时只用现有题库组卷
        }
    }

    private String stripFences(String raw)
    {
        if (raw == null)
        {
            return "{}";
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
