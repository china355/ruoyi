package com.ruoyi.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import com.ruoyi.ai.llm.LlmClient;

/**
 * AI 模块 Bean 配置：模型客户端与生成任务线程池。
 *
 * @author ruoyi-ai
 */
@Configuration
public class AiConfig
{
    @Bean
    public LlmClient llmClient(AiProperties properties)
    {
        return new LlmClient(properties);
    }

    /** 生成任务异步执行线程池（单机演示规模，队列有界） */
    @Bean("aiTaskExecutor")
    public ThreadPoolTaskExecutor aiTaskExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(20);
        executor.setThreadNamePrefix("ai-generate-");
        executor.initialize();
        return executor;
    }
}
