package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiGenerateTask;
import com.ruoyi.ai.domain.AiResource;

/**
 * 生成任务与资源 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiTaskMapper
{
    int insertTask(AiGenerateTask task);

    AiGenerateTask selectTaskById(@Param("id") Long id);

    List<AiGenerateTask> selectTaskList(AiGenerateTask task);

    int updateTask(AiGenerateTask task);

    int insertResource(AiResource resource);

    AiResource selectResourceById(@Param("id") Long id);

    List<AiResource> selectResourceList(AiResource resource);

    List<AiResource> selectAuditList(AiResource resource);

    int updateResource(AiResource resource);

    int deleteResourceById(@Param("id") Long id);

    /** 已发布且审核通过的资源（供推送与辅导引用） */
    List<AiResource> selectPublishedByPointId(@Param("pointId") Long pointId);

    /** 统计各状态任务数 */
    int countTaskByStatus(@Param("status") String status);
}
