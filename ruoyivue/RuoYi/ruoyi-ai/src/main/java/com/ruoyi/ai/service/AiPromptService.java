package com.ruoyi.ai.service;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.ai.domain.AiPromptTemplate;
import com.ruoyi.ai.mapper.AiAdminMapper;

/**
 * 提示词模板服务：优先取数据库最新版模板，库中缺失时用代码内置兜底。
 * 模板占位符形如 {{point}}，调用方传入变量表渲染。
 *
 * @author ruoyi-ai
 */
@Service
public class AiPromptService
{
    @Autowired
    private AiAdminMapper adminMapper;

    /** 各 Agent 的内置兜底提示词（数据库种子数据丢失时仍可工作） */
    private static final Map<String, String> DEFAULTS = new HashMap<>();

    static
    {
        DEFAULTS.put("profile", "你是学习画像分析师。根据对话内容抽取画像，只输出 JSON：{\"basic\":{\"grade\":\"\",\"major\":\"\",\"course\":\"\"},\"level\":{\"subject\":\"\",\"selfRated\":0},\"goal\":\"\",\"style\":[],\"timePerDay\":0,\"weakPoints\":[],\"interests\":[],\"behavior\":{\"accuracy\":0,\"completion\":0,\"totalMinutes\":0}}。对话内容：{{input}}");
        DEFAULTS.put("planner", "你是学习规划师。根据画像与知识点输出步骤数组 JSON：[{\"title\":\"\",\"pointName\":\"\",\"orderNum\":1,\"suggestType\":\"\"}]。画像：{{profile}}；知识点：{{input}}");
        DEFAULTS.put("doc", "你是大学课程讲师。针对知识点 {{point}} 写 Markdown 讲解文档，含目标、前置知识、讲解、示例、小结。只输出 Markdown。");
        DEFAULTS.put("mindmap", "针对知识点 {{point}}，只输出思维导图 JSON：{\"root\":{\"label\":\"\",\"children\":[{\"label\":\"\",\"children\":[]}]}}。");
        DEFAULTS.put("quiz", "针对知识点 {{point}}，难度 {{difficulty}}，只输出题目 JSON：{\"questions\":[{\"type\":\"choice\",\"stem\":\"\",\"options\":[],\"answer\":\"\",\"analysis\":\"\",\"difficulty\":1}]}，共 5 题。");
        DEFAULTS.put("reading", "针对知识点 {{point}}，只输出拓展阅读 JSON：{\"items\":[{\"title\":\"\",\"source\":\"\",\"level\":\"\",\"minutes\":10,\"summary\":\"\"}]}。");
        DEFAULTS.put("script", "针对知识点 {{point}}，只输出分镜脚本 JSON：{\"title\":\"\",\"scenes\":[{\"index\":1,\"duration\":\"30s\",\"visual\":\"\",\"narration\":\"\"}]}，5-8 镜。");
        DEFAULTS.put("code", "针对知识点 {{point}}，只输出代码案例 JSON：{\"language\":\"java\",\"code\":\"\",\"explanation\":\"\",\"steps\":[],\"expectedOutput\":\"\"}。");
        DEFAULTS.put("reviewer", "你是内容审核员。检查内容是否存在事实错误、超范围、格式问题。只输出 JSON：{\"passed\":true,\"issues\":[]}。内容：{{input}}");
        DEFAULTS.put("tutor", "你是耐心细致的大学课程辅导老师。结合画像 {{profile}} 与知识库片段 {{context}} 回答问题，使用 Markdown。涉及已生成资源时标注 [[CARD:资源ID]]。");
    }

    /** 取某 Agent 的最新模板内容 */
    public String getTemplate(String agentCode)
    {
        try
        {
            AiPromptTemplate t = adminMapper.selectLatestPromptByCode(agentCode);
            if (t != null && t.getContent() != null && !t.getContent().isBlank())
            {
                return t.getContent();
            }
        }
        catch (Exception ignored)
        {
            // 数据库未初始化时回退内置模板
        }
        return DEFAULTS.getOrDefault(agentCode, "你是学习助手。{{input}}");
    }

    /** 渲染模板：把 {{key}} 替换为变量值 */
    public String render(String template, Map<String, String> vars)
    {
        if (template == null)
        {
            return "";
        }
        String out = template;
        if (vars != null)
        {
            for (Map.Entry<String, String> e : vars.entrySet())
            {
                out = out.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
            }
        }
        return out;
    }
}
