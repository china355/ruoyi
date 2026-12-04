package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 知识点对象 ai_knowledge_point
 *
 * @author ruoyi-ai
 */
public class AiKnowledgePoint extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 知识点ID */
    private Long id;

    /** 章节ID */
    private Long chapterId;

    /** 知识点名称 */
    private String name;

    /** 排序 */
    private Integer sort;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getChapterId()
    {
        return chapterId;
    }

    public void setChapterId(Long chapterId)
    {
        this.chapterId = chapterId;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public Integer getSort()
    {
        return sort;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }
}
