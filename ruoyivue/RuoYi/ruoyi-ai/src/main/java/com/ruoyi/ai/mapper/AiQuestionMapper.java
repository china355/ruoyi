package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiMistake;
import com.ruoyi.ai.domain.AiPracticeRecord;
import com.ruoyi.ai.domain.AiQuestion;

/**
 * 题库 / 练习 / 错题 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiQuestionMapper
{
    List<AiQuestion> selectQuestionList(AiQuestion question);

    AiQuestion selectQuestionById(@Param("id") Long id);

    int insertQuestion(AiQuestion question);

    int updateQuestion(AiQuestion question);

    int deleteQuestionById(@Param("id") Long id);

    /** 按知识点随机取题（组卷用） */
    List<AiQuestion> selectRandomByPoints(@Param("pointIds") List<Long> pointIds,
            @Param("difficulty") Integer difficulty, @Param("count") int count);

    int insertPracticeRecord(AiPracticeRecord record);

    List<AiPracticeRecord> selectPracticeRecordsByUserId(@Param("userId") Long userId);

    int insertMistake(AiMistake mistake);

    List<AiMistake> selectMistakeList(AiMistake mistake);

    AiMistake selectMistakeById(@Param("id") Long id);

    int updateMistake(AiMistake mistake);
}
