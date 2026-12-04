package com.ruoyi.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 大模型配置属性：全部来自 application.yml，而 yml 中的值来自环境变量。
 * 密钥只允许出现在环境变量 / .env 中，禁止写入代码与配置文件。
 *
 * @author ruoyi-ai
 */
@Component
@ConfigurationProperties(prefix = "ai.llm")
public class AiProperties
{
    /** 模型服务地址（OpenAI 兼容），默认 SiliconFlow */
    private String baseUrl = "https://api.siliconflow.cn/v1";

    /** API Key：仅从环境变量 SILICONFLOW_API_KEY 读取，代码中永不出现明文 */
    private String apiKey = "";

    /** 默认模型，由环境变量 SILICONFLOW_MODEL 覆盖 */
    private String model = "deepseek-ai/DeepSeek-V3.2";

    /** 采样温度 */
    private double temperature = 0.7;

    /** 最大输出 token 数 */
    private int maxTokens = 2048;

    /** 调用超时（秒） */
    private int timeoutSeconds = 120;

    /**
     * Mock 开关：未配置 API Key 时自动进入 Mock 模式，返回内置示例内容，
     * 保证无密钥时全链路仍可演示；配置了 Key 后自动关闭。
     */
    private boolean mockEnabled = true;

    public String getBaseUrl()
    {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl)
    {
        this.baseUrl = baseUrl;
    }

    public String getApiKey()
    {
        return apiKey;
    }

    public void setApiKey(String apiKey)
    {
        this.apiKey = apiKey;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public double getTemperature()
    {
        return temperature;
    }

    public void setTemperature(double temperature)
    {
        this.temperature = temperature;
    }

    public int getMaxTokens()
    {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens)
    {
        this.maxTokens = maxTokens;
    }

    public int getTimeoutSeconds()
    {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds)
    {
        this.timeoutSeconds = timeoutSeconds;
    }

    public boolean isMockEnabled()
    {
        return mockEnabled;
    }

    public void setMockEnabled(boolean mockEnabled)
    {
        this.mockEnabled = mockEnabled;
    }

    /** 是否真正调用模型服务：配置了 Key 且未强制 Mock */
    public boolean isRealCall()
    {
        return apiKey != null && !apiKey.isBlank() && !mockEnabled;
    }
}
