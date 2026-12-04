package com.ruoyi.ai.llm;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.ai.config.AiProperties;

/**
 * SiliconFlow 模型客户端（OpenAI 兼容接口）。
 * 仅后端持有 API Key；未配置 Key 时自动走 Mock 模式，返回内置示例内容，
 * 保证无密钥时全链路仍可演示。调用结果携带 token 用量与耗时，供统计埋点。
 *
 * @author ruoyi-ai
 */
public class LlmClient
{
    private final AiProperties properties;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public LlmClient(AiProperties properties)
    {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    /** 一次聊天请求的结果 */
    public static class ChatResult
    {
        public String content;
        public int totalTokens;
        public long durationMs;
        public boolean mock;
    }

    /** 调用参数覆盖（为空时取 AiProperties 默认值；DB 模型配置优先于环境默认值） */
    public static class CallOptions
    {
        public String model;
        public Double temperature;
        public Integer maxTokens;
        public Integer timeoutSeconds;
    }

    /** 非流式调用：返回完整回答。mockKind 用于 Mock 模式选择示例内容 */
    public ChatResult chat(List<Map<String, String>> messages, String responseFormat, String mockKind)
    {
        return chat(messages, responseFormat, mockKind, null);
    }

    /** 非流式调用（可覆盖模型参数） */
    public ChatResult chat(List<Map<String, String>> messages, String responseFormat, String mockKind, CallOptions opts)
    {
        long start = System.currentTimeMillis();
        ChatResult result = new ChatResult();
        result.mock = !properties.isRealCall();
        if (result.mock)
        {
            result.content = MockContent.of(mockKind, messages);
            result.totalTokens = 0;
            result.durationMs = System.currentTimeMillis() - start;
            return result;
        }
        String model = opts != null && opts.model != null ? opts.model : properties.getModel();
        double temperature = opts != null && opts.temperature != null ? opts.temperature : properties.getTemperature();
        int maxTokens = opts != null && opts.maxTokens != null ? opts.maxTokens : properties.getMaxTokens();
        int timeout = opts != null && opts.timeoutSeconds != null ? opts.timeoutSeconds : properties.getTimeoutSeconds();
        try
        {
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", temperature);
            body.put("max_tokens", maxTokens);
            if (responseFormat != null)
            {
                Map<String, Object> fmt = new HashMap<>();
                fmt.put("type", "json_object");
                body.put("response_format", fmt);
            }
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.getBaseUrl() + "/chat/completions"))
                    .timeout(Duration.ofSeconds(timeout))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200)
            {
                throw new RuntimeException("模型服务返回 HTTP " + response.statusCode() + "：" + truncate(response.body(), 200));
            }
            JsonNode root = mapper.readTree(response.body());
            result.content = root.path("choices").path(0).path("message").path("content").asText("");
            result.totalTokens = root.path("usage").path("total_tokens").asInt(0);
        }
        catch (RuntimeException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new RuntimeException("调用模型服务失败：" + e.getMessage(), e);
        }
        result.durationMs = System.currentTimeMillis() - start;
        return result;
    }

    /**
     * 流式调用：逐段回调 delta 文本，结束时回调 null。
     * 返回本次调用的用量信息（流式响应一般不含 usage，按 0 计）。
     */
    public ChatResult chatStream(List<Map<String, String>> messages, Consumer<String> onDelta, String mockKind)
    {
        return chatStream(messages, onDelta, mockKind, null);
    }

    /** 流式调用（可覆盖模型参数） */
    public ChatResult chatStream(List<Map<String, String>> messages, Consumer<String> onDelta, String mockKind, CallOptions opts)
    {
        long start = System.currentTimeMillis();
        ChatResult result = new ChatResult();
        result.mock = !properties.isRealCall();
        if (result.mock)
        {
            String text = MockContent.of(mockKind, messages);
            for (String part : splitChunks(text))
            {
                onDelta.accept(part);
            }
            onDelta.accept(null);
            result.content = text;
            result.durationMs = System.currentTimeMillis() - start;
            return result;
        }
        String model = opts != null && opts.model != null ? opts.model : properties.getModel();
        double temperature = opts != null && opts.temperature != null ? opts.temperature : properties.getTemperature();
        int maxTokens = opts != null && opts.maxTokens != null ? opts.maxTokens : properties.getMaxTokens();
        int timeout = opts != null && opts.timeoutSeconds != null ? opts.timeoutSeconds : properties.getTimeoutSeconds();
        try
        {
            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", temperature);
            body.put("max_tokens", maxTokens);
            body.put("stream", true);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.getBaseUrl() + "/chat/completions"))
                    .timeout(Duration.ofSeconds(timeout))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();
            HttpResponse<java.io.InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() != 200)
            {
                String err = new String(response.body().readAllBytes(), StandardCharsets.UTF_8);
                throw new RuntimeException("模型服务返回 HTTP " + response.statusCode() + "：" + truncate(err, 200));
            }
            StringBuilder full = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8)))
            {
                String line;
                while ((line = reader.readLine()) != null)
                {
                    line = line.trim();
                    if (!line.startsWith("data:"))
                    {
                        continue;
                    }
                    String data = line.substring(5).trim();
                    if ("[DONE]".equals(data))
                    {
                        break;
                    }
                    JsonNode root = mapper.readTree(data);
                    String delta = root.path("choices").path(0).path("delta").path("content").asText("");
                    if (!delta.isEmpty())
                    {
                        full.append(delta);
                        onDelta.accept(delta);
                    }
                }
            }
            onDelta.accept(null);
            result.content = full.toString();
        }
        catch (RuntimeException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new RuntimeException("调用模型服务失败：" + e.getMessage(), e);
        }
        result.durationMs = System.currentTimeMillis() - start;
        return result;
    }

    private List<String> splitChunks(String text)
    {
        List<String> chunks = new ArrayList<>();
        int size = 12;
        for (int i = 0; i < text.length(); i += size)
        {
            chunks.add(text.substring(i, Math.min(text.length(), i + size)));
        }
        if (chunks.isEmpty())
        {
            chunks.add("");
        }
        return chunks;
    }

    private String truncate(String s, int max)
    {
        if (s == null)
        {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    /** 组装 OpenAI 格式消息 */
    public static Map<String, String> msg(String role, String content)
    {
        Map<String, String> m = new HashMap<>();
        m.put("role", role);
        m.put("content", content);
        return m;
    }
}
