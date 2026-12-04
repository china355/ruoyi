package com.ruoyi.ai.util;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.VueTokenUtils;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;

/**
 * AI 接口身份工具：复用 Vue3 适配层的轻量令牌（Authorization: Bearer）。
 * 本后端为 Shiro 单体版，/ai/** 在 Shiro 中放行 anon，由各 Controller 在此鉴权。
 *
 * @author ruoyi-ai
 */
@Component
public class AiAuthHelper
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    /** 从请求头解析令牌对应的用户，失败返回 null */
    public SysUser getUser(HttpServletRequest request)
    {
        String auth = request.getHeader("Authorization");
        String token = null;
        if (StringUtils.isNotEmpty(auth) && auth.startsWith("Bearer "))
        {
            token = auth.substring(7);
        }
        if (StringUtils.isEmpty(token))
        {
            token = request.getParameter("token");
        }
        String loginName = VueTokenUtils.parseLoginName(token);
        return loginName == null ? null : userService.selectUserByLoginName(loginName);
    }

    /** 是否管理员（拥有 admin 角色键，或为超级管理员账号） */
    public boolean isAdmin(SysUser user)
    {
        if (user == null)
        {
            return false;
        }
        if (user.isAdmin())
        {
            return true;
        }
        List<SysRole> roles = roleService.selectRolesByUserId(user.getUserId());
        if (roles != null)
        {
            for (SysRole role : roles)
            {
                if ("admin".equals(role.getRoleKey()))
                {
                    return true;
                }
            }
        }
        return false;
    }
}
