package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学习行为日志对象 ai_behavior_log
 *
 * @author ruoyi-ai
 */
public class AiBehaviorLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 日志ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 行为类型：VIEW/COMPLETE/PRACTICE/FEEDBACK */
    private String behaviorType;

    /** 资源ID */
    private Long resourceId;

    /** 停留秒数 */
    private Integer durationSeconds;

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

    public String getBehaviorType()
    {
        return behaviorType;
    }

    public void setBehaviorType(String behaviorType)
    {
        this.behaviorType = behaviorType;
    }

    public Long getResourceId()
    {
        return resourceId;
    }

    public void setResourceId(Long resourceId)
    {
        this.resourceId = resourceId;
    }

    public Integer getDurationSeconds()
    {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds)
    {
        this.durationSeconds = durationSeconds;
    }
}
