package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiLearningPath;
import com.ruoyi.ai.domain.AiPathStep;

/**
 * 学习路径 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiPathMapper
{
    int insertPath(AiLearningPath path);

    int insertStep(AiPathStep step);

    AiLearningPath selectLatestPathByUserId(@Param("userId") Long userId);

    List<AiPathStep> selectStepsByPathId(@Param("pathId") Long pathId);

    AiPathStep selectStepById(@Param("id") Long id);

    int updateStep(AiPathStep step);

    int updatePath(AiLearningPath path);
}
