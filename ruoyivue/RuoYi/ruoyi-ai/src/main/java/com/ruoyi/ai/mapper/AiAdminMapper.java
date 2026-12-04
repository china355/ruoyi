package com.ruoyi.ai.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiAgentConfig;
import com.ruoyi.ai.domain.AiApiCallLog;
import com.ruoyi.ai.domain.AiFeedback;
import com.ruoyi.ai.domain.AiModelConfig;
import com.ruoyi.ai.domain.AiPromptTemplate;

/**
 * 后台管理 Mapper：智能体 / 提示词 / 模型参数 / 统计
 *
 * @author ruoyi-ai
 */
public interface AiAdminMapper
{
    List<AiAgentConfig> selectAgentList(AiAgentConfig config);

    AiAgentConfig selectAgentById(@Param("id") Long id);

    AiAgentConfig selectAgentByCode(@Param("agentCode") String agentCode);

    int insertAgent(AiAgentConfig config);

    int updateAgent(AiAgentConfig config);

    int deleteAgentById(@Param("id") Long id);

    List<AiPromptTemplate> selectPromptList(AiPromptTemplate template);

    AiPromptTemplate selectPromptById(@Param("id") Long id);

    AiPromptTemplate selectLatestPromptByCode(@Param("agentCode") String agentCode);

    int insertPrompt(AiPromptTemplate template);

    int updatePrompt(AiPromptTemplate template);

    int deletePromptById(@Param("id") Long id);

    AiModelConfig selectModelConfig();

    int updateModelConfig(AiModelConfig config);

    int insertApiCallLog(AiApiCallLog log);

    List<AiApiCallLog> selectApiCallLogList(AiApiCallLog log);

    Map<String, Object> selectApiCallSummary();

    int insertFeedback(AiFeedback feedback);

    List<AiFeedback> selectFeedbackByResourceId(@Param("resourceId") Long resourceId);

    /** 后台看板计数：用户数 / 资源数 / 任务数 / 今日调用数 */
    Map<String, Object> selectDashboardCounts();

    /** 行为分析：活跃用户数与完成率 */
    Map<String, Object> selectBehaviorSummary();

    /** 薄弱知识点分布：取错题最多的前 8 个知识点 */
    List<Map<String, Object>> selectWeakPointStats();

    /** 近 7 天学习分钟趋势（以行为日志条数近似） */
    List<Map<String, Object>> selectDailyTrend();

    /** 学习行为日志写入（资源查看/完成时记录） */
    int insertBehaviorLog(@Param("userId") Long userId, @Param("behaviorType") String behaviorType,
            @Param("resourceId") Long resourceId, @Param("durationSeconds") Integer durationSeconds);

    /** 某学生的练习正确率与完成情况（评估用） */
    Map<String, Object> selectPracticeStatsByUserId(@Param("userId") Long userId);
}
