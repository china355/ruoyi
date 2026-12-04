package com.ruoyi.ai.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.ai.service.AiAdminService;

/**
 * 学生端通用接口：课程知识树
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai")
public class AiCommonController extends AiBaseController
{
    @Autowired
    private AiAdminService adminService;

    /** 课程—章节—知识点树 */
    @GetMapping("/knowledge/tree")
    public AjaxResult tree(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        return AjaxResult.success(adminService.knowledgeTree());
    }
}
