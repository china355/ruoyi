package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.ai.domain.AiStudentProfile;
import com.ruoyi.ai.llm.LlmClient;
import com.ruoyi.ai.mapper.AiAdminMapper;
import com.ruoyi.ai.mapper.AiStudentProfileMapper;

/**
 * 画像服务：对话抽取、合并、看板评分。
 * 画像 JSON 结构见 docs/api-contract.md 第 2 节（8 个维度）。
 *
 * @author ruoyi-ai
 */
@Service
public class AiProfileService
{
    @Autowired
    private AiStudentProfileMapper profileMapper;

    @Autowired
    private AiAdminMapper adminMapper;

    @Autowired
    private AiLlmService llmService;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 空画像 JSON */
    public static final String EMPTY_PROFILE = "{\"basic\":{\"grade\":\"\",\"major\":\"\",\"course\":\"\"},"
            + "\"level\":{\"subject\":\"\",\"selfRated\":0},\"goal\":\"\",\"style\":[],\"timePerDay\":0,"
            + "\"weakPoints\":[],\"interests\":[],\"behavior\":{\"accuracy\":0,\"completion\":0,\"totalMinutes\":0}}";

    public AiStudentProfile getProfile(Long userId)
    {
        AiStudentProfile p = profileMapper.selectByUserId(userId);
        if (p == null)
        {
            p = new AiStudentProfile();
            p.setUserId(userId);
            p.setProfileJson(EMPTY_PROFILE);
            p.setVersion(0);
        }
        return p;
    }

    /**
     * 对话抽取一轮：模型从本轮消息中抽取画像增量，合并入已有画像。
     * 返回 {reply, profileDelta, finished} 供 Controller 组装。
     */
    public Map<String, Object> chatExtract(Long userId, String loginName, String message)
    {
        AiStudentProfile current = getProfile(userId);
        String previousJson = current.getProfileJson();
        Map<String, String> vars = new HashMap<>();
        vars.put("input", message);
        String raw = llmService.callAgent("profile", vars, "请抽取画像，只输出 JSON。", true, "profile", userId);
        String deltaJson = stripFences(raw);
        String merged = mergeProfile(previousJson, deltaJson);
        int newVersion = (current.getVersion() == null ? 0 : current.getVersion()) + 1;
        if (current.getId() == null)
        {
            current.setProfileJson(merged);
            current.setVersion(newVersion);
            current.setUpdateSource("chat");
            current.setCreateBy(loginName);
            profileMapper.insertProfile(current);
        }
        else
        {
            current.setProfileJson(merged);
            current.setVersion(newVersion);
            current.setUpdateSource("chat");
            current.setUpdateBy(loginName);
            profileMapper.updateProfile(current);
        }
        Map<String, Object> out = new HashMap<>();
        out.put("reply", naturalReply(merged, message, userId));
        out.put("profileDelta", diffProfiles(previousJson, merged));
        out.put("finished", isProfileComplete(merged));
        out.put("version", newVersion);
        return out;
    }

    /** 手动编辑画像：整体替换，版本号 +1 */
    public int updateManual(Long userId, String loginName, String profileJson)
    {
        try
        {
            mapper.readTree(profileJson);
        }
        catch (Exception e)
        {
            throw new RuntimeException("画像 JSON 格式不正确");
        }
        AiStudentProfile current = getProfile(userId);
        int newVersion = (current.getVersion() == null ? 0 : current.getVersion()) + 1;
        current.setProfileJson(profileJson);
        current.setVersion(newVersion);
        current.setUpdateSource("manual");
        if (current.getId() == null)
        {
            current.setCreateBy(loginName);
            profileMapper.insertProfile(current);
        }
        else
        {
            current.setUpdateBy(loginName);
            profileMapper.updateProfile(current);
        }
        return newVersion;
    }

    /** 画像看板：8 个维度得分（0-100） */
    public List<Map<String, Object>> board(Long userId)
    {
        AiStudentProfile p = getProfile(userId);
        JsonNode root;
        try
        {
            root = mapper.readTree(p.getProfileJson());
        }
        catch (Exception e)
        {
            root = mapper.createObjectNode();
        }
        Map<String, Object> stats = practiceStats(userId);
        double accuracy = toDouble(stats.get("accuracy")) * 100;

        List<Map<String, Object>> dims = new ArrayList<>();
        dims.add(dim("basic", "基础信息", scoreBasic(root), "年级、专业与课程信息完整度"));
        dims.add(dim("level", "学科基础水平", scoreLevel(root), "自评基础水平（1-5 级）"));
        dims.add(dim("goal", "学习目标", textScore(root.path("goal").asText("")), "目标是否明确具体"));
        dims.add(dim("style", "学习风格偏好", arrayScore(root.path("style")), "偏好越明确，资源越合身"));
        dims.add(dim("time", "可投入时间", timeScore(root.path("timePerDay").asInt(0)), "每天可投入的学习时长"));
        dims.add(dim("weak", "薄弱知识点", weakScore(root.path("weakPoints")), "已识别的薄弱点数量"));
        dims.add(dim("interest", "兴趣方向", arrayScore(root.path("interests")), "兴趣方向明确度"));
        dims.add(dim("behavior", "历史行为表现", (int) Math.round(accuracy), "练习正确率（行为回流）"));
        return dims;
    }

    /** 行为回流：练习正确率写回画像 behavior.accuracy（不覆盖其它字段） */
    public void refreshBehavior(Long userId)
    {
        Map<String, Object> stats = practiceStats(userId);
        double accuracy = toDouble(stats.get("accuracy"));
        AiStudentProfile p = profileMapper.selectByUserId(userId);
        if (p == null)
        {
            return;
        }
        try
        {
            ObjectNode root = (ObjectNode) mapper.readTree(p.getProfileJson());
            ObjectNode behavior = root.has("behavior") && root.get("behavior").isObject()
                    ? (ObjectNode) root.get("behavior") : mapper.createObjectNode();
            behavior.put("accuracy", Math.round(accuracy * 100.0) / 100.0);
            root.set("behavior", behavior);
            p.setProfileJson(mapper.writeValueAsString(root));
            p.setUpdateSource("behavior");
            profileMapper.updateProfile(p);
        }
        catch (Exception ignored)
        {
        }
    }

    // ---------- 内部工具 ----------

    private Map<String, Object> practiceStats(Long userId)
    {
        try
        {
            Map<String, Object> m = adminMapper.selectPracticeStatsByUserId(userId);
            return m == null ? new HashMap<>() : m;
        }
        catch (Exception e)
        {
            return new HashMap<>();
        }
    }

    /** 合并画像：增量中非空字段覆盖已有字段，对象类型按字段合并 */
    String mergeProfile(String baseJson, String deltaJson)
    {
        try
        {
            ObjectNode base = (ObjectNode) mapper.readTree(baseJson);
            JsonNode delta = mapper.readTree(deltaJson);
            mergeNode(base, delta);
            return mapper.writeValueAsString(base);
        }
        catch (Exception e)
        {
            return baseJson;
        }
    }

    private void mergeNode(ObjectNode base, JsonNode delta)
    {
        Iterator<Map.Entry<String, JsonNode>> it = delta.fields();
        while (it.hasNext())
        {
            Map.Entry<String, JsonNode> e = it.next();
            JsonNode v = e.getValue();
            if (v.isNull())
            {
                continue;
            }
            if (v.isTextual() && v.asText().isBlank())
            {
                continue;
            }
            if (v.isArray() && v.size() == 0)
            {
                continue;
            }
            if (v.isNumber() && v.asDouble() == 0)
            {
                continue;
            }
            if (v.isObject() && base.has(e.getKey()) && base.get(e.getKey()).isObject())
            {
                mergeNode((ObjectNode) base.get(e.getKey()), v);
            }
            else
            {
                base.set(e.getKey(), v);
            }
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
        int begin = s.indexOf('{');
        int end = s.lastIndexOf('}');
        if (begin >= 0 && end > begin)
        {
            s = s.substring(begin, end + 1);
        }
        return s;
    }

    /** 按缺失维度追问，全部齐全则确认完成 */
    /** 计算画像实际变化：只保留发生改变的字段，避免把未提及的空占位字段展示给用户 */
    private Map<String, Object> diffProfiles(String beforeJson, String afterJson)
    {
        Map<String, Object> changed = new LinkedHashMap<>();
        try
        {
            JsonNode before = mapper.readTree(beforeJson == null || beforeJson.isBlank() ? EMPTY_PROFILE : beforeJson);
            JsonNode after = mapper.readTree(afterJson);
            diffNode("", before, after, changed);
        }
        catch (Exception ignored)
        {
            // 解析失败时返回空增量，不影响画像保存
        }
        return changed;
    }

    private void diffNode(String prefix, JsonNode before, JsonNode after, Map<String, Object> out)
    {
        if (after == null || after.isNull())
        {
            return;
        }
        if (after.isObject())
        {
            Iterator<Map.Entry<String, JsonNode>> it = after.fields();
            while (it.hasNext())
            {
                Map.Entry<String, JsonNode> entry = it.next();
                String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
                JsonNode beforeChild = before == null || before.isMissingNode() ? null : before.get(entry.getKey());
                JsonNode afterChild = entry.getValue();
                if (afterChild != null && afterChild.isObject())
                {
                    diffNode(key, beforeChild, afterChild, out);
                }
                else if (beforeChild == null || !beforeChild.equals(afterChild))
                {
                    out.put(key, mapper.convertValue(afterChild, Object.class));
                }
            }
        }
        else if (before == null || !before.equals(after))
        {
            out.put(prefix, mapper.convertValue(after, Object.class));
        }
    }

    /** 画像对话的自然语言回复：模型基于学生最新发言追问缺失信息；失败时退回固定提问 */
    private String naturalReply(String merged, String message, Long userId)
    {
        try
        {
            String system = "你是亲切的学习画像采集助手。根据学生最新发言和当前已有画像，用1-3句自然中文回应，"
                    + "并追问一个最关键的缺失信息（年级、专业、课程、学习目标、基础水平、学习偏好、每日时长、薄弱知识点）。"
                    + "不要输出 JSON，不要罗列字段，只输出对话文字。";
            String reply = llmService.chatOnce(system,
                    "当前画像：" + merged + "\n学生最新发言：" + message, "chat", userId);
            if (reply != null && !reply.isBlank())
            {
                return reply.trim();
            }
        }
        catch (RuntimeException ignored)
        {
            // 模型不可用时退回固定提问，保证采集流程不中断
        }
        return nextQuestion(merged);
    }

    private String nextQuestion(String profileJson)
    {
        try
        {
            JsonNode root = mapper.readTree(profileJson);
            if (root.path("goal").asText("").isBlank())
            {
                return "记下了。再说说你的学习目标吧，比如这学期想掌握哪些内容、要不要应付考试？";
            }
            if (root.path("level").path("selfRated").asInt(0) == 0)
            {
                return "目标清楚了。你觉得自己这门课的基础怎么样？按 1-5 分大概打几分，哪些地方最吃力？";
            }
            if (root.path("style").size() == 0)
            {
                return "了解。平时你更喜欢哪种学习方式？比如看图文讲解、刷题，还是看视频、动手写代码？";
            }
            if (root.path("timePerDay").asInt(0) == 0)
            {
                return "最后问一下，你每天大概能投入多少分钟学习这门课？";
            }
            return "画像基本完整了！你可以到画像看板查看，也可以直接去生成工作台按画像生成学习资源。";
        }
        catch (Exception e)
        {
            return "收到，我记下了。还可以继续补充你的基础、目标或薄弱知识点。";
        }
    }

    private boolean isProfileComplete(String profileJson)
    {
        try
        {
            JsonNode root = mapper.readTree(profileJson);
            return !root.path("goal").asText("").isBlank()
                    && root.path("level").path("selfRated").asInt(0) > 0
                    && root.path("timePerDay").asInt(0) > 0;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private Map<String, Object> dim(String key, String label, int score, String desc)
    {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        m.put("score", Math.max(0, Math.min(100, score)));
        m.put("desc", desc);
        return m;
    }

    private int scoreBasic(JsonNode root)
    {
        int n = 0;
        if (!root.path("basic").path("grade").asText("").isBlank())
        {
            n++;
        }
        if (!root.path("basic").path("major").asText("").isBlank())
        {
            n++;
        }
        if (!root.path("basic").path("course").asText("").isBlank())
        {
            n++;
        }
        return n * 33 + (n == 3 ? 1 : 0);
    }

    private int scoreLevel(JsonNode root)
    {
        return root.path("level").path("selfRated").asInt(0) * 20;
    }

    private int textScore(String s)
    {
        return s == null || s.isBlank() ? 20 : 85;
    }

    private int arrayScore(JsonNode arr)
    {
        if (!arr.isArray() || arr.size() == 0)
        {
            return 20;
        }
        return Math.min(90, 50 + arr.size() * 15);
    }

    private int timeScore(int minutes)
    {
        if (minutes <= 0)
        {
            return 20;
        }
        return Math.min(95, 30 + minutes);
    }

    private int weakScore(JsonNode arr)
    {
        if (!arr.isArray())
        {
            return 50;
        }
        // 薄弱点已识别是好事：识别得越多，画像越精准（分数反映画像完整度而非掌握度）
        return arr.size() == 0 ? 30 : Math.min(90, 50 + arr.size() * 10);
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

    /** 供其它服务读取画像原文 */
    public String getProfileJson(Long userId)
    {
        return getProfile(userId).getProfileJson();
    }
}
