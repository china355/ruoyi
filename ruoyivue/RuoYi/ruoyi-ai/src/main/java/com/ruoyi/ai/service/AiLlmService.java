package com.ruoyi.ai.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.ai.config.AiProperties;
import com.ruoyi.ai.domain.AiApiCallLog;
import com.ruoyi.ai.domain.AiModelConfig;
import com.ruoyi.ai.llm.LlmClient;
import com.ruoyi.ai.mapper.AiAdminMapper;

/**
 * 模型调用服务：统一入口，负责模板渲染、参数合并（DB 模型配置优先于环境默认值）、
 * 调用统计埋点。业务代码不直接接触 LlmClient 与 API Key。
 *
 * @author ruoyi-ai
 */
@Service
public class AiLlmService
{
    @Autowired
    private LlmClient llmClient;

    @Autowired
    private AiProperties properties;

    @Autowired
    private AiPromptService promptService;

    @Autowired
    private AiAdminMapper adminMapper;

    /** 生效的调用参数：DB 配置优先，缺失时用环境默认值 */
    public LlmClient.CallOptions effectiveOptions()
    {
        LlmClient.CallOptions opts = new LlmClient.CallOptions();
        try
        {
            AiModelConfig cfg = adminMapper.selectModelConfig();
            if (cfg != null)
            {
                opts.model = cfg.getModel();
                if (cfg.getTemperature() != null)
                {
                    opts.temperature = cfg.getTemperature().doubleValue();
                }
                opts.maxTokens = cfg.getMaxTokens();
                opts.timeoutSeconds = cfg.getTimeoutSeconds();
            }
        }
        catch (Exception ignored)
        {
            // 数据库未初始化时用环境默认值
        }
        if (opts.model == null || opts.model.isBlank())
        {
            opts.model = properties.getModel();
        }
        return opts;
    }

    public String effectiveModel()
    {
        return effectiveOptions().model;
    }

    /**
     * 调用某 Agent：system 为渲染后的模板，user 为任务指令。
     * jsonMode 为 true 时要求模型输出 JSON（response_format=json_object）。
     */
    public String callAgent(String agentCode, Map<String, String> vars, String userText,
            boolean jsonMode, String mockKind, Long userId)
    {
        String system = promptService.render(promptService.getTemplate(agentCode), vars);
        List<Map<String, String>> messages = List.of(
                LlmClient.msg("system", system),
                LlmClient.msg("user", userText));
        long start = System.currentTimeMillis();
        try
        {
            LlmClient.ChatResult r = llmClient.chat(messages, jsonMode ? "json" : null, mockKind, effectiveOptions());
            logCall(userId, r.totalTokens, System.currentTimeMillis() - start, "SUCCESS");
            return r.content;
        }
        catch (RuntimeException e)
        {
            logCall(userId, 0, System.currentTimeMillis() - start, "FAILED");
            throw e;
        }
    }

    /**
     * 直接以 system + user 两条消息调用模型（不走 Agent 模板），
     * 用于画像对话等需要自然语言回复、而非 JSON 输出的场景。
     */
    public String chatOnce(String system, String user, String mockKind, Long userId)
    {
        List<Map<String, String>> messages = List.of(
                LlmClient.msg("system", system),
                LlmClient.msg("user", user));
        long start = System.currentTimeMillis();
        try
        {
            LlmClient.ChatResult r = llmClient.chat(messages, null, mockKind, effectiveOptions());
            logCall(userId, r.totalTokens, System.currentTimeMillis() - start, "SUCCESS");
            return r.content;
        }
        catch (RuntimeException e)
        {
            logCall(userId, 0, System.currentTimeMillis() - start, "FAILED");
            throw e;
        }
    }

    /** 流式调用辅导 Agent，delta 回调，结束回调 null */
    public String streamTutor(Map<String, String> vars, String question, String historyText,
            Consumer<String> onDelta, Long userId)
    {
        String system = promptService.render(promptService.getTemplate("tutor"), vars);
        List<Map<String, String>> messages = List.of(
                LlmClient.msg("system", system),
                LlmClient.msg("user", (historyText == null ? "" : historyText + "\n") + question));
        long start = System.currentTimeMillis();
        try
        {
            LlmClient.ChatResult r = llmClient.chatStream(messages, onDelta, "tutor", effectiveOptions());
            logCall(userId, r.totalTokens, System.currentTimeMillis() - start, "SUCCESS");
            return r.content;
        }
        catch (RuntimeException e)
        {
            logCall(userId, 0, System.currentTimeMillis() - start, "FAILED");
            throw e;
        }
    }

    /** 是否已配置真实 Key（供后台密钥状态页使用，只返回布尔值） */
    public boolean isKeyConfigured()
    {
        return properties.getApiKey() != null && !properties.getApiKey().isBlank();
    }

    private void logCall(Long userId, int tokens, long durationMs, String status)
    {
        try
        {
            AiApiCallLog log = new AiApiCallLog();
            log.setUserId(userId);
            log.setModel(effectiveModel());
            log.setTokens(tokens);
            log.setDurationMs((int) Math.min(durationMs, Integer.MAX_VALUE));
            log.setStatus(status);
            // 费用估算：按每千 token 0.002 元估算，仅供参考
            log.setCost(BigDecimal.valueOf(tokens * 0.000002));
            adminMapper.insertApiCallLog(log);
        }
        catch (Exception ignored)
        {
            // 统计写入失败不影响主流程
        }
    }
}
