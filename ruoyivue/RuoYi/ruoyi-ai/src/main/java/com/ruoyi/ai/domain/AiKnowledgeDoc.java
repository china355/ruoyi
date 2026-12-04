package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 知识库文档对象 ai_knowledge_doc
 *
 * @author ruoyi-ai
 */
public class AiKnowledgeDoc extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文档ID */
    private Long id;

    /** 挂接知识点ID */
    private Long pointId;

    /** 知识点名称（关联查询，非入库字段） */
    private String pointName;

    /** 文档标题 */
    private String title;

    /** 文档内容（纯文本） */
    private String content;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getPointId()
    {
        return pointId;
    }

    public void setPointId(Long pointId)
    {
        this.pointId = pointId;
    }

    public String getPointName()
    {
        return pointName;
    }

    public void setPointName(String pointName)
    {
        this.pointName = pointName;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }
}
