package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学习路径步骤对象 ai_path_step
 *
 * @author ruoyi-ai
 */
public class AiPathStep extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 步骤ID */
    private Long id;

    /** 路径ID */
    private Long pathId;

    /** 步骤标题 */
    private String title;

    /** 知识点ID */
    private Long pointId;

    /** 知识点名称（关联查询，非入库字段） */
    private String pointName;

    /** 关联资源ID */
    private Long resourceId;

    /** 步骤顺序 */
    private Integer orderNum;

    /** 状态：TODO/DOING/DONE */
    private String status;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getPathId()
    {
        return pathId;
    }

    public void setPathId(Long pathId)
    {
        this.pathId = pathId;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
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

    public Long getResourceId()
    {
        return resourceId;
    }

    public void setResourceId(Long resourceId)
    {
        this.resourceId = resourceId;
    }

    public Integer getOrderNum()
    {
        return orderNum;
    }

    public void setOrderNum(Integer orderNum)
    {
        this.orderNum = orderNum;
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
