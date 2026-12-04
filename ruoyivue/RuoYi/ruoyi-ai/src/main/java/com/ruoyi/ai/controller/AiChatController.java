package com.ruoyi.ai.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.ai.domain.AiChatMessage;
import com.ruoyi.ai.domain.AiChatSession;
import com.ruoyi.ai.service.AiChatService;

/**
 * 智能辅导问答接口：SSE 流式输出 + 会话管理。
 * 会话标识为前端生成的 sessionKey 字符串，首次 SSE 调用时建会话。
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai/chat")
public class AiChatController extends AiBaseController
{
    @Autowired
    private AiChatService chatService;

    @Autowired
    @Qualifier("aiTaskExecutor")
    private Executor taskExecutor;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 流式问答：请求 {message, sessionId}，响应 text/event-stream */
    @PostMapping("/sse")
    public SseEmitter sse(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录或登录已过期");
        }
        String message = body.get("message") == null ? "" : String.valueOf(body.get("message"));
        String sessionKey = body.get("sessionId") == null ? "" : String.valueOf(body.get("sessionId"));
        if (sessionKey.isBlank())
        {
            sessionKey = "session-" + System.currentTimeMillis();
        }
        if (message.isBlank())
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "消息不能为空");
        }
        final String key = sessionKey;
        SseEmitter emitter = new SseEmitter(180000L);
        taskExecutor.execute(() ->
        {
            try
            {
                chatService.askStream(user.getUserId(), key, message, delta ->
                {
                    try
                    {
                        if (delta == null)
                        {
                            emitter.send(SseEmitter.event().data("[DONE]"));
                            emitter.complete();
                        }
                        else
                        {
                            Map<String, String> evt = new LinkedHashMap<>();
                            evt.put("delta", delta);
                            emitter.send(SseEmitter.event().data(mapper.writeValueAsString(evt)));
                        }
                    }
                    catch (Exception e)
                    {
                        emitter.completeWithError(e);
                    }
                });
            }
            catch (Exception e)
            {
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }

    /** 会话列表 */
    @GetMapping("/sessions")
    public AjaxResult sessions(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (AiChatSession s : chatService.sessions(user.getUserId()))
        {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("sessionId", s.getSessionKey());
            m.put("title", s.getTitle());
            m.put("createTime", s.getCreateTime());
            out.add(m);
        }
        return AjaxResult.success(out);
    }

    /** 会话历史消息：{id} 为 sessionKey */
    @GetMapping("/session/{id}")
    public AjaxResult history(@PathVariable("id") String sessionKey, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (AiChatMessage m : chatService.history(user.getUserId(), sessionKey))
        {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("role", m.getRole());
            item.put("content", m.getContent());
            item.put("createTime", m.getCreateTime());
            out.add(item);
        }
        return AjaxResult.success(out);
    }
}
