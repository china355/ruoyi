package com.ruoyi.ai.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;

/**
 * 辅导会话与消息 Mapper
 *
 * @author ruoyi-ai
 */
public interface AiChatMapper
{
    AiChatSession selectSessionByKey(@Param("userId") Long userId, @Param("sessionKey") String sessionKey);

    AiChatSession selectSessionById(@Param("id") Long id);

    int insertSession(AiChatSession session);

    int updateSession(AiChatSession session);

    List<AiChatSession> selectSessionsByUserId(@Param("userId") Long userId);

    int insertMessage(AiChatMessage message);

    List<AiChatMessage> selectMessagesBySessionId(@Param("sessionId") Long sessionId);
}
