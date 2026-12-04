package com.ruoyi.ai.controller;

import java.util.ArrayList;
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
import com.ruoyi.ai.service.AiPathService;

/**
 * 学习路径与推送接口
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai")
public class AiPathController extends AiBaseController
{
    @Autowired
    private AiPathService pathService;

    /** 生成学习路径：{pointIds:[...]} */
    @PostMapping("/path/generate")
    public AjaxResult generate(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        List<Long> pointIds = toLongList(body.get("pointIds"));
        if (pointIds.isEmpty())
        {
            return AjaxResult.error("请选择知识点");
        }
        try
        {
            Long pathId = pathService.generatePath(user.getUserId(), user.getLoginName(), pointIds);
            return AjaxResult.success(Map.of("pathId", pathId));
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 当前路径 */
    @GetMapping("/path/current")
    public AjaxResult current(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        Map<String, Object> data = pathService.currentPath(user.getUserId());
        return AjaxResult.success(data);
    }

    /** 步骤完成打勾 */
    @PostMapping("/path/step/{id}/complete")
    public AjaxResult complete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        try
        {
            pathService.completeStep(user.getUserId(), id);
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 个性化资源推送 */
    @GetMapping("/recommend")
    public AjaxResult recommend(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        return AjaxResult.success(pathService.recommend(user.getUserId()));
    }

    @SuppressWarnings("unchecked")
    private List<Long> toLongList(Object o)
    {
        List<Long> out = new ArrayList<>();
        if (o instanceof List)
        {
            for (Object v : (List<Object>) o)
            {
                try
                {
                    out.add(Long.valueOf(String.valueOf(v)));
                }
                catch (Exception ignored)
                {
                }
            }
        }
        return out;
    }
}
