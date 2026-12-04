package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiPathTemplate;

/**
 * 学习路径模板 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiPathTemplateMapper
{
    List<AiPathTemplate> selectTemplateList(AiPathTemplate template);

    AiPathTemplate selectTemplateById(@Param("id") Long id);

    int insertTemplate(AiPathTemplate template);

    int updateTemplate(AiPathTemplate template);

    int deleteTemplateById(@Param("id") Long id);
}
