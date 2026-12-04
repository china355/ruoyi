package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 生成任务对象 ai_generate_task
 *
 * @author ruoyi-ai
 */
public class AiGenerateTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 资源类型：DOC/MINDMAP/QUIZ/READING/SCRIPT/CODE */
    private String resourceType;

    /** 知识点ID */
    private Long pointId;

    /** 知识点名称（关联查询，非入库字段） */
    private String pointName;

    /** 难度1-3 */
    private Integer difficulty;

    /** 生成参数JSON */
    private String paramJson;

    /** 状态：PENDING/RUNNING/REVIEWING/SUCCESS/FAILED/REJECTED */
    private String status;

    /** 进度0-100 */
    private Integer progress;

    /** 失败原因 */
    private String errorMsg;

    /** 生成出的资源ID */
    private Long resourceId;

    /** 重试次数 */
    private Integer retryCount;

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

    public String getResourceType()
    {
        return resourceType;
    }

    public void setResourceType(String resourceType)
    {
        this.resourceType = resourceType;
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

    public Integer getDifficulty()
    {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty)
    {
        this.difficulty = difficulty;
    }

    public String getParamJson()
    {
        return paramJson;
    }

    public void setParamJson(String paramJson)
    {
        this.paramJson = paramJson;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getProgress()
    {
        return progress;
    }

    public void setProgress(Integer progress)
    {
        this.progress = progress;
    }

    public String getErrorMsg()
    {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg)
    {
        this.errorMsg = errorMsg;
    }

    public Long getResourceId()
    {
        return resourceId;
    }

    public void setResourceId(Long resourceId)
    {
        this.resourceId = resourceId;
    }

    public Integer getRetryCount()
    {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount)
    {
        this.retryCount = retryCount;
    }
}
