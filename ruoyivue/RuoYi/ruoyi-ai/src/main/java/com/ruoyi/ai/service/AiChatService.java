package com.ruoyi.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;
import com.ruoyi.ai.domain.AiKnowledgeDoc;
import com.ruoyi.ai.mapper.AiChatMapper;
import com.ruoyi.ai.mapper.AiKnowledgeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
* 辅导问答服务：会话管理（前端生成的 sessionKey 首次调用时建会话）与流式问答上下文组装。
*
* @author ruoyi-ai
*/
@Service
public class AiChatService
{
@Autowired
private AiChatMapper chatMapper;

@Autowired
private AiKnowledgeMapper knowledgeMapper;

@Autowired
private AiProfileService profileService;

@Autowired
private AiLlmService llmService;

/** 按 sessionKey 取或建会话 */
public AiChatSession getOrCreateSession(Long userId, String sessionKey)
{
AiChatSession session = chatMapper.selectSessionByKey(userId, sessionKey);
if (session == null)
{
session = new AiChatSession();
session.setUserId(userId);
session.setSessionKey(sessionKey);
session.setTitle("新的辅导会话");
chatMapper.insertSession(session);
}
return session;
}

/** 流式问答：保存用户消息，流式生成并保存助手消息 */
public String askStream(Long userId, String sessionKey, String question, Consumer<String> onDelta)
{
AiChatSession session = getOrCreateSession(userId, sessionKey);
saveMessage(session.getId(), "user", question);
if (session.getTitle() == null || "新的辅导会话".equals(session.getTitle()))
{
session.setTitle(question.length() > 20? question.substring(0, 20): question);
chatMapper.updateSession(session);
}
Map<String, String> vars = new HashMap<>();
vars.put("profile", profileService.getProfileJson(userId));
vars.put("context", buildContext(userId));
String answer = llmService.streamTutor(vars, question, "", onDelta, userId);
saveMessage(session.getId(), "assistant", answer);
return answer;
}

public List<AiChatSession> sessions(Long userId)
{
return chatMapper.selectSessionsByUserId(userId);
}

/** 按 sessionKey 取历史消息 */
public List<AiChatMessage> history(Long userId, String sessionKey)
{
AiChatSession session = chatMapper.selectSessionByKey(userId, sessionKey);
if (session == null)
{
return new ArrayList<>();
}
return chatMapper.selectMessagesBySessionId(session.getId());
}

private void saveMessage(Long sessionId, String role, String content)
{
AiChatMessage m = new AiChatMessage();
m.setSessionId(sessionId);
m.setRole(role);
m.setContent(content);
chatMapper.insertMessage(m);
}

/** 辅导上下文：薄弱知识点挂接的知识库文档片段（截断，避免上下文过长） */
private String buildContext(Long userId)
{
StringBuilder ctx = new StringBuilder();
try
{
com.fasterxml.jackson.databind.JsonNode root = new com.fasterxml.jackson.databind.ObjectMapper()
.readTree(profileService.getProfileJson(userId));
com.fasterxml.jackson.databind.JsonNode weak = root.path("weakPoints");
if (weak.isArray())
{
for (com.fasterxml.jackson.databind.JsonNode n: weak)
{
AiKnowledgePointQuery q = new AiKnowledgePointQuery(n.asText());
List<com.ruoyi.ai.domain.AiKnowledgePoint> pts = knowledgeMapper.selectPointList(q.toQuery());
for (com.ruoyi.ai.domain.AiKnowledgePoint p: pts)
{
List<AiKnowledgeDoc> docs = knowledgeMapper.selectDocsByPointId(p.getId());
for (AiKnowledgeDoc d: docs)
{
String c = d.getContent() == null? "": d.getContent();
ctx.append("")
.append(c.length() > 800? c.substring(0, 800): c).append("\n");
}
}
}
}
}
catch (Exception ignored)
{
}
return ctx.toString();
}

/** 仅为复用 selectPointList 的 name 查询而设的小封装 */
private static class AiKnowledgePointQuery
{
private final String name;

AiKnowledgePointQuery(String name)
{
this.name = name;
}

com.ruoyi.ai.domain.AiKnowledgePoint toQuery()
{
com.ruoyi.ai.domain.AiKnowledgePoint q = new com.ruoyi.ai.domain.AiKnowledgePoint();
q.setName(name);
return q;
}
}
}
