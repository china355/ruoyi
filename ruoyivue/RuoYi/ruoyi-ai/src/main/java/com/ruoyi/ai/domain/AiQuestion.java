package com.ruoyi.ai.domain;

import java.util.List;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 题库题目对象 ai_question
 *
 * @author ruoyi-ai
 */
public class AiQuestion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 题目ID */
    private Long id;

    /** 知识点ID */
    private Long pointId;

    /** 知识点名称（关联查询，非入库字段） */
    private String pointName;

    /** 题型：choice/fill/qa */
    private String type;

    /** 题干 */
    private String stem;

    /** 选项JSON数组 */
    private String optionsJson;

    /** 选项数组（接口读写用，入库时转为 optionsJson） */
    private List<String> options;

    /** 答案 */
    private String answer;

    /** 解析 */
    private String analysis;

    /** 难度1-3 */
    private Integer difficulty;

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

    public String getType()
    {
        return type;
    }

    public void setType(String type)
    {
        this.type = type;
    }

    public String getStem()
    {
        return stem;
    }

    public void setStem(String stem)
    {
        this.stem = stem;
    }

    public String getOptionsJson()
    {
        return optionsJson;
    }

    public void setOptionsJson(String optionsJson)
    {
        this.optionsJson = optionsJson;
    }

    public List<String> getOptions()
    {
        return options;
    }

    public void setOptions(List<String> options)
    {
        this.options = options;
    }

    public String getAnswer()
    {
        return answer;
    }

    public void setAnswer(String answer)
    {
        this.answer = answer;
    }

    public String getAnalysis()
    {
        return analysis;
    }

    public void setAnalysis(String analysis)
    {
        this.analysis = analysis;
    }

    public Integer getDifficulty()
    {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty)
    {
        this.difficulty = difficulty;
    }
}
