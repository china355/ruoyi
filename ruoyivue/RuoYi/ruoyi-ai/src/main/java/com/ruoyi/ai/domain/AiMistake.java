package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 错题本对象 ai_mistake
 *
 * @author ruoyi-ai
 */
public class AiMistake extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 错题ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 题目ID */
    private Long questionId;

    /** 题目（关联查询，非入库字段） */
    private AiQuestion question;

    /** 状态：TODO/DONE */
    private String status;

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

    public Long getQuestionId()
    {
        return questionId;
    }

    public void setQuestionId(Long questionId)
    {
        this.questionId = questionId;
    }

    public AiQuestion getQuestion()
    {
        return question;
    }

    public void setQuestion(AiQuestion question)
    {
        this.question = question;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }
}
