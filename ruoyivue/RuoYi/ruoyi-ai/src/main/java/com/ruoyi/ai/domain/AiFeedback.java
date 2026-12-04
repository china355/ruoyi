package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 资源反馈对象 ai_feedback
 *
 * @author ruoyi-ai
 */
public class AiFeedback extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 反馈ID */
    private Long id;

    /** 资源ID */
    private Long resourceId;

    /** 学生用户ID */
    private Long userId;

    /** 评分1-5 */
    private Integer rating;

    /** 意见 */
    private String comment;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getResourceId()
    {
        return resourceId;
    }

    public void setResourceId(Long resourceId)
    {
        this.resourceId = resourceId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Integer getRating()
    {
        return rating;
    }

    public void setRating(Integer rating)
    {
        this.rating = rating;
    }

    public String getComment()
    {
        return comment;
    }

    public void setComment(String comment)
    {
        this.comment = comment;
    }
}
