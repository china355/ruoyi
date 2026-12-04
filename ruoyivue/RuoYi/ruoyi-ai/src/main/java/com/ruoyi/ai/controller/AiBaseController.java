package com.ruoyi.ai.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.ai.util.AiAuthHelper;

/**
 * AI 接口基类：Token 鉴权（复用 Vue3 适配层令牌）与分页能力（继承 RuoYi BaseController）。
 *
 * @author ruoyi-ai
 */
public class AiBaseController extends BaseController
{
    @Autowired
    protected AiAuthHelper authHelper;

    /** 当前登录用户，未登录返回 null */
    protected SysUser currentUser(HttpServletRequest request)
    {
        return authHelper.getUser(request);
    }

    /** 未登录时的 401 响应 */
    protected AjaxResult unauthorized()
    {
        AjaxResult r = AjaxResult.error("未登录或登录已过期");
        r.put("code", 401);
        return r;
    }

    /** 无权限时的 403 响应 */
    protected AjaxResult forbidden()
    {
        AjaxResult r = AjaxResult.error("无权限访问");
        r.put("code", 403);
        return r;
    }
}
