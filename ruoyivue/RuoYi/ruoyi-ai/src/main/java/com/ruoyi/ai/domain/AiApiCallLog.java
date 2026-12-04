package com.ruoyi.ai.domain;

import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * API调用统计对象 ai_api_call_log
 *
 * @author ruoyi-ai
 */
public class AiApiCallLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 日志ID */
    private Long id;

    /** 调用用户ID */
    private Long userId;

    /** 模型名称 */
    private String model;

    /** Token 用量 */
    private Integer tokens;

    /** 耗时毫秒 */
    private Integer durationMs;

    /** 状态：SUCCESS/FAILED */
    private String status;

    /** 费用估算（元） */
    private BigDecimal cost;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public Integer getTokens()
    {
        return tokens;
    }

    public void setTokens(Integer tokens)
    {
        this.tokens = tokens;
    }

    public Integer getDurationMs()
    {
        return durationMs;
    }

    public void setDurationMs(Integer durationMs)
    {
        this.durationMs = durationMs;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public BigDecimal getCost()
    {
        return cost;
    }

    public void setCost(BigDecimal cost)
    {
        this.cost = cost;
    }
}
