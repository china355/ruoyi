package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 练习记录对象 ai_practice_record
 *
 * @author ruoyi-ai
 */
public class AiPracticeRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 试卷标识（UUID） */
    private String paperId;

    /** 得分 */
    private Integer score;

    /** 总分/总题数 */
    private Integer total;

    /** 答题明细JSON */
    private String detailJson;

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

    public String getPaperId()
    {
        return paperId;
    }

    public void setPaperId(String paperId)
    {
        this.paperId = paperId;
    }

    public Integer getScore()
    {
        return score;
    }

    public void setScore(Integer score)
    {
        this.score = score;
    }

    public Integer getTotal()
    {
        return total;
    }

    public void setTotal(Integer total)
    {
        this.total = total;
    }

    public String getDetailJson()
    {
        return detailJson;
    }

    public void setDetailJson(String detailJson)
    {
        this.detailJson = detailJson;
    }
}
