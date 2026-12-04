package com.ruoyi.ai.domain;

import java.util.List;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学习路径对象 ai_learning_path
 *
 * @author ruoyi-ai
 */
public class AiLearningPath extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 路径ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 路径标题 */
    private String title;

    /** 完成进度0-100 */
    private Integer progress;

    /** 步骤列表（关联查询，非入库字段） */
    private List<AiPathStep> steps;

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

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Integer getProgress()
    {
        return progress;
    }

    public void setProgress(Integer progress)
    {
        this.progress = progress;
    }

    public List<AiPathStep> getSteps()
    {
        return steps;
    }

    public void setSteps(List<AiPathStep> steps)
    {
        this.steps = steps;
    }
}
