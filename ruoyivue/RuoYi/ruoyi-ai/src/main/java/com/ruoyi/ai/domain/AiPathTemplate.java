package com.ruoyi.ai.domain;

import java.util.List;
import java.util.Map;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 学习路径模板对象 ai_path_template（后台模板管理用）
 *
 * @author ruoyi-ai
 */
public class AiPathTemplate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 模板ID */
    private Long id;

    /** 模板名称 */
    private String name;

    /** 步骤JSON：[{"title":"","pointId":1,"orderNum":1}] */
    private String stepsJson;

    /** 步骤数组（接口读写用，入库时转为 stepsJson，非入库字段） */
    private List<Map<String, Object>> steps;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getStepsJson()
    {
        return stepsJson;
    }

    public void setStepsJson(String stepsJson)
    {
        this.stepsJson = stepsJson;
    }

    public List<Map<String, Object>> getSteps()
    {
        return steps;
    }

    public void setSteps(List<Map<String, Object>> steps)
    {
        this.steps = steps;
    }
}
