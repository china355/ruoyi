package com.ruoyi.ai.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.ai.domain.AiStudentProfile;
import com.ruoyi.ai.service.AiProfileService;

/**
 * 画像接口：对话采集 / 查询 / 编辑 / 看板
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai/profile")
public class AiProfileController extends AiBaseController
{
    @Autowired
    private AiProfileService profileService;

    /** 对话式画像采集：请求 {message}，响应 {reply, profileDelta, finished, version} */
    @PostMapping("/chat")
    public AjaxResult chat(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        String message = body.get("message") == null ? "" : String.valueOf(body.get("message"));
        if (message.isBlank())
        {
            return AjaxResult.error("消息不能为空");
        }
        try
        {
            Map<String, Object> result = profileService.chatExtract(user.getUserId(), user.getLoginName(), message);
            return AjaxResult.success(result);
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 我的画像 */
    @GetMapping("/me")
    public AjaxResult me(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        AiStudentProfile p = profileService.getProfile(user.getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("profileJson", p.getProfileJson());
        data.put("version", p.getVersion());
        data.put("updateTime", p.getUpdateTime());
        return AjaxResult.success(data);
    }

    /** 手动编辑画像：请求画像 JSON 整体 */
    @PutMapping("/me")
    public AjaxResult updateMe(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        String profileJson = body.get("profileJson") == null ? null : String.valueOf(body.get("profileJson"));
        if (profileJson == null && body.containsKey("basic"))
        {
            // 前端直接传画像对象时，整体序列化后保存
            try
            {
                profileJson = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(body);
            }
            catch (Exception e)
            {
                return AjaxResult.error("画像数据格式不正确");
            }
        }
        if (profileJson == null)
        {
            return AjaxResult.error("画像数据不能为空");
        }
        try
        {
            int version = profileService.updateManual(user.getUserId(), user.getLoginName(), profileJson);
            Map<String, Object> data = new HashMap<>();
            data.put("version", version);
            return AjaxResult.success(data);
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 画像看板：8 个维度得分 */
    @GetMapping("/board")
    public AjaxResult board(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        AiStudentProfile p = profileService.getProfile(user.getUserId());
        List<Map<String, Object>> dims = profileService.board(user.getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("dimensions", dims);
        data.put("version", p.getVersion());
        data.put("updateTime", p.getUpdateTime());
        return AjaxResult.success(data);
    }
}
