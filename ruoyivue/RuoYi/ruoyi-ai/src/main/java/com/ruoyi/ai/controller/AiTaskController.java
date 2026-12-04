package com.ruoyi.ai.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.ai.domain.AiGenerateTask;
import com.ruoyi.ai.domain.AiResource;
import com.ruoyi.ai.service.AiAdminService;
import com.ruoyi.ai.service.AiGenerationService;

/**
 * 生成任务与资源接口
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai")
public class AiTaskController extends AiBaseController
{
    @Autowired
    private AiGenerationService generationService;

    @Autowired
    private AiAdminService adminService;

    /** 下单生成：{resourceType, pointId, difficulty, remark} */
    @PostMapping("/task/generate")
    public AjaxResult generate(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        String resourceType = stringOf(body.get("resourceType"));
        Long pointId = longOf(body.get("pointId"));
        Integer difficulty = intOf(body.get("difficulty"), 1);
        String remark = stringOf(body.get("remark"));
        if (resourceType.isBlank() || pointId == null)
        {
            return AjaxResult.error("资源类型与知识点不能为空");
        }
        try
        {
            Long taskId = generationService.createTask(user.getUserId(), user.getLoginName(),
                    resourceType, pointId, difficulty, remark);
            Map<String, Object> data = new HashMap<>();
            data.put("taskId", taskId);
            return AjaxResult.success(data);
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 任务详情 */
    @GetMapping("/task/{id}")
    public AjaxResult taskDetail(@PathVariable("id") Long id, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        AiGenerateTask task = adminService.taskGet(id);
        if (task == null)
        {
            return AjaxResult.error("任务不存在");
        }
        if (!user.getUserId().equals(task.getUserId()) && !authHelper.isAdmin(user))
        {
            return forbidden();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("taskId", task.getId());
        data.put("status", task.getStatus());
        data.put("progress", task.getProgress());
        data.put("resourceId", task.getResourceId());
        data.put("resourceType", task.getResourceType());
        data.put("pointName", task.getPointName());
        data.put("errorMsg", task.getErrorMsg());
        return AjaxResult.success(data);
    }

    /** 我的任务列表 */
    @GetMapping("/task/list")
    public TableDataInfo taskList(AiGenerateTask query, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            TableDataInfo info = new TableDataInfo();
            info.setCode(401);
            info.setMsg("未登录或登录已过期");
            return info;
        }
        query.setUserId(user.getUserId());
        startPage();
        List<AiGenerateTask> list = adminService.taskMonitorList(query);
        return getDataTable(list);
    }

    /** 我的资源列表 */
    @GetMapping("/resource/list")
    public TableDataInfo resourceList(AiResource query, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            TableDataInfo info = new TableDataInfo();
            info.setCode(401);
            info.setMsg("未登录或登录已过期");
            return info;
        }
        query.setUserId(user.getUserId());
        startPage();
        List<AiResource> list = adminService.resourceList(query);
        return getDataTable(list);
    }

    /** 资源详情（仅本人或管理员可见） */
    @GetMapping("/resource/{id}")
    public AjaxResult resourceDetail(@PathVariable("id") Long id, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        AiResource r = adminService.resourceGet(id);
        if (r == null)
        {
            return AjaxResult.error("资源不存在");
        }
        if (!user.getUserId().equals(r.getUserId()) && !authHelper.isAdmin(user))
        {
            return forbidden();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", r.getId());
        data.put("resourceType", r.getResourceType());
        data.put("title", r.getTitle());
        data.put("content", r.getContent());
        data.put("status", r.getAuditStatus());
        data.put("auditStatus", r.getAuditStatus());
        data.put("publishStatus", r.getPublishStatus());
        data.put("pointName", r.getPointName());
        data.put("pointId", r.getPointId());
        return AjaxResult.success(data);
    }

    /** 资源反馈：{rating, comment} */
    @PostMapping("/resource/{id}/feedback")
    public AjaxResult feedback(@PathVariable("id") Long id, @RequestBody Map<String, Object> body,
            HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        Integer rating = intOf(body.get("rating"), 5);
        String comment = stringOf(body.get("comment"));
        adminService.submitFeedback(id, user.getUserId(), rating, comment);
        return AjaxResult.success();
    }

    private String stringOf(Object o)
    {
        return o == null ? "" : String.valueOf(o);
    }

    private Long longOf(Object o)
    {
        if (o == null)
        {
            return null;
        }
        try
        {
            return Long.valueOf(String.valueOf(o));
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private Integer intOf(Object o, int def)
    {
        if (o == null)
        {
            return def;
        }
        try
        {
            return Integer.valueOf(String.valueOf(o));
        }
        catch (Exception e)
        {
            return def;
        }
    }
}
