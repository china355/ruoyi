package com.ruoyi.ai.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学生画像对象 ai_student_profile
 *
 * @author ruoyi-ai
 */
public class AiStudentProfile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 画像ID */
    private Long id;

    /** 学生用户ID */
    private Long userId;

    /** 画像JSON（8个维度） */
    private String profileJson;

    /** 版本号 */
    private Integer version;

    /** 更新来源：chat对话/behavior行为/manual手动 */
    private String updateSource;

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

    public String getProfileJson()
    {
        return profileJson;
    }

    public void setProfileJson(String profileJson)
    {
        this.profileJson = profileJson;
    }

    public Integer getVersion()
    {
        return version;
    }

    public void setVersion(Integer version)
    {
        this.version = version;
    }

    public String getUpdateSource()
    {
        return updateSource;
    }

    public void setUpdateSource(String updateSource)
    {
        this.updateSource = updateSource;
    }
}
