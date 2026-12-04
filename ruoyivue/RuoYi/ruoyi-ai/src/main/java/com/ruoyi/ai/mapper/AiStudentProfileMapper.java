package com.ruoyi.ai.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiStudentProfile;

/**
 * 学生画像 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiStudentProfileMapper
{
    AiStudentProfile selectByUserId(@Param("userId") Long userId);

    int insertProfile(AiStudentProfile profile);

    int updateProfile(AiStudentProfile profile);
}
