package com.ruoyi.common.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.ruoyi.common.utils.security.Md5Utils;

/**
 * 前后端分离适配用的轻量无状态令牌工具。
 *
 * 令牌格式：base64(loginName) + "." + md5(loginName + SECRET)
 * 仅用于本环境中 Vue3 前端与 Shiro 单体后端之间的身份传递，
 * 使 /getInfo、/getRouters 不再依赖 JSESSIONID（规避 session 轮转导致的 Cookie 竞态）。
 */
public class VueTokenUtils
{
    private static final String SECRET = "ruoyi-vue3-adapter-2026";

    /** 生成令牌 */
    public static String createToken(String loginName)
    {
        String enc = Base64.getEncoder().encodeToString(loginName.getBytes(StandardCharsets.UTF_8));
        String sign = Md5Utils.hash(loginName + SECRET);
        return enc + "." + sign;
    }

    /** 解析并校验令牌，成功返回 loginName，失败返回 null */
    public static String parseLoginName(String token)
    {
        try
        {
            if (token == null || !token.contains("."))
            {
                return null;
            }
            String[] parts = token.split("\\.", 2);
            String loginName = new String(Base64.getDecoder().decode(parts[0]), StandardCharsets.UTF_8);
            String expect = Md5Utils.hash(loginName + SECRET);
            if (expect.equalsIgnoreCase(parts[1]))
            {
                return loginName;
            }
        }
        catch (Exception e)
        {
            return null;
        }
        return null;
    }
}
