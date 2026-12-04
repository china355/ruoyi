package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiKnowledgeChapter;
import com.ruoyi.ai.domain.AiKnowledgeCourse;
import com.ruoyi.ai.domain.AiKnowledgeDoc;
import com.ruoyi.ai.domain.AiKnowledgePoint;

/**
 * 课程知识库 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiKnowledgeMapper
{
    List<AiKnowledgeCourse> selectCourseList(AiKnowledgeCourse course);

    AiKnowledgeCourse selectCourseById(@Param("id") Long id);

    int insertCourse(AiKnowledgeCourse course);

    int updateCourse(AiKnowledgeCourse course);

    int deleteCourseById(@Param("id") Long id);

    List<AiKnowledgeChapter> selectChapterList(AiKnowledgeChapter chapter);

    AiKnowledgeChapter selectChapterById(@Param("id") Long id);

    int insertChapter(AiKnowledgeChapter chapter);

    int updateChapter(AiKnowledgeChapter chapter);

    int deleteChapterById(@Param("id") Long id);

    List<AiKnowledgePoint> selectPointList(AiKnowledgePoint point);

    AiKnowledgePoint selectPointById(@Param("id") Long id);

    List<AiKnowledgePoint> selectPointsByIds(@Param("ids") List<Long> ids);

    int insertPoint(AiKnowledgePoint point);

    int updatePoint(AiKnowledgePoint point);

    int deletePointById(@Param("id") Long id);

    List<AiKnowledgeDoc> selectDocList(AiKnowledgeDoc doc);

    AiKnowledgeDoc selectDocById(@Param("id") Long id);

    List<AiKnowledgeDoc> selectDocsByPointId(@Param("pointId") Long pointId);

    int insertDoc(AiKnowledgeDoc doc);

    int deleteDocById(@Param("id") Long id);
}
