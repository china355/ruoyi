package com.ruoyi.web.controller.system;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.VueTokenUtils;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysMenuService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 前后端分离(Vue3)适配接口
 *
 * 本后端为 Shiro 单体版，缺少 RuoYi-Vue3 前端必需的 /getInfo、/getRouters。
 * 本控制器基于 sys_menu / sys_user / sys_role 现有数据，输出标准若依 Vue3 契约，
 * 使前端可完成登录后的用户信息加载与动态路由(addRoutes)装配。
 * 路由名称(name)使用 Menu_{id} 保证大驼峰、全局唯一、非中文（keep-alive 依赖）。
 *
 * @author ruoyi
 */
@RestController
public class SysVue3Controller extends BaseController
{
    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysDictDataService dictDataService;

    /**
     * 角色列表（Vue3 前端 GET + rows/total 分页格式）
     * GET /system/role/list
     */
    @GetMapping("/system/role/list")
    public TableDataInfo listRoles(SysRole role)
    {
        startPage();
        List<SysRole> list = roleService.selectRoleList(role);
        return getDataTable(list);
    }

    /** 从请求头解析 token 对应的用户，失败返回 null */
    private SysUser getUserByToken(HttpServletRequest request)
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

    /** 获取用户信息 */
    @GetMapping("/getInfo")
    public AjaxResult getInfo(HttpServletRequest request)
    {
        SysUser user = getUserByToken(request);
        if (user == null)
        {
            AjaxResult unauthorized = AjaxResult.error("未登录或登录已过期");
            unauthorized.put("code", 401);
            return unauthorized;
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", user.isAdmin() ? new String[] { "admin" }
                : roleService.selectRoleKeys(user.getUserId()).toArray(new String[0]));
        ajax.put("permissions", user.isAdmin() ? new String[] { "*:*:*" }
                : menuService.selectPermsByUserId(user.getUserId()).toArray(new String[0]));
        return ajax;
    }

    /** 获取路由信息（后端菜单管理动态路由） */
    @GetMapping("/getRouters")
    public AjaxResult getRouters(HttpServletRequest request)
    {
        SysUser user = getUserByToken(request);
        if (user == null)
        {
            AjaxResult unauthorized = AjaxResult.error("未登录或登录已过期");
            unauthorized.put("code", 401);
            return unauthorized;
        }
        List<SysMenu> menus = menuService.selectMenusByUser(user);
        return AjaxResult.success(buildRouters(menus, true));
    }

    /**
     * 根据字典类型查询字典数据（Vue3 前端 useDict 依赖）
     * GET /system/dict/data/type/{dictType}
     */
    @GetMapping("/system/dict/data/type/{dictType}")
    public AjaxResult getDictsByType(@PathVariable("dictType") String dictType)
    {
        SysDictData query = new SysDictData();
        query.setDictType(dictType);
        query.setStatus("0");
        List<SysDictData> list = dictDataService.selectDictDataList(query);
        return AjaxResult.success(list);
    }

    /** 将老版 sys_menu 转换为 Vue3 路由结构 */
    private List<RouterVo> buildRouters(List<SysMenu> menus, boolean top)
    {
        List<RouterVo> result = new ArrayList<RouterVo>();
        if (menus == null)
        {
            return result;
        }
        for (SysMenu menu : menus)
        {
            String menuType = menu.getMenuType();
            // 按钮(F)不生成路由
            if ("F".equals(menuType))
            {
                continue;
            }
            RouterVo vo = new RouterVo();
            String url = normalizeUrl(menu.getUrl(), menu.getMenuId());
            vo.setName("Menu" + menu.getMenuId());
            vo.setHidden(!isVisible(menu));

            MetaVo meta = new MetaVo();
            meta.setTitle(menu.getMenuName());
            meta.setIcon(toSvgIcon(menu.getIcon()));

            // 外链菜单：用 InnerLink 组件，path 必须带 /
            boolean isOuterLink = menu.getUrl() != null && menu.getUrl().trim().startsWith("http");

            if ("M".equals(menuType))
            {
                // 目录：组件固定 Layout，路由地址写一级 path（始终带 /）
                String dirPath = "/" + url.replaceAll("^/+", "");
                vo.setPath(dirPath);
                vo.setComponent("Layout");
                meta.setPerms("");
                vo.setMeta(meta);
                List<SysMenu> children = menu.getChildren();
                if (children != null && !children.isEmpty())
                {
                    vo.setRedirect(dirPath);
                    vo.setChildren(buildRouters(children, false));
                }
            }
            else
            {
                // 菜单(C)：component 由 url 推导；顶层 path 带 /，子级用末段相对路径
                String seg = lastSegment(url);
                if (isOuterLink)
                {
                    vo.setComponent("InnerLink");
                    meta.setLink(url.trim());
                    vo.setPath("/" + seg);
                }
                else
                {
                    vo.setComponent(toComponent(url));
                    meta.setPerms(toVue3Perms(menu.getPerms()));
                    vo.setPath(top ? ("/" + seg) : seg);
                }
                vo.setMeta(meta);
            }
            result.add(vo);
        }
        return result;
    }

    /** url 为 # / 空 / 外链时用 menuId 兜底 */
    private String normalizeUrl(String url, Long menuId)
    {
        if (url == null || url.trim().isEmpty() || "#".equals(url.trim()) || url.trim().startsWith("http"))
        {
            return "menu-" + menuId;
        }
        return url.trim();
    }

    /** /system/user -> system/user/index */
    private String toComponent(String url)
    {
        String p = url.startsWith("/") ? url.substring(1) : url;
        int q = p.indexOf('?');
        if (q > 0)
        {
            p = p.substring(0, q);
        }
        return p.endsWith("/index") ? p : p + "/index";
    }

    /** 取 url 最后一段作为子路由 path */
    private String lastSegment(String url)
    {
        String p = url;
        int q = p.indexOf('?');
        if (q > 0)
        {
            p = p.substring(0, q);
        }
        int idx = p.lastIndexOf('/');
        return idx >= 0 ? p.substring(idx + 1) : p;
    }

    /** visible: 0 显示 / 1 隐藏 */
    private boolean isVisible(SysMenu menu)
    {
        return menu.getVisible() == null || "0".equals(menu.getVisible());
    }

    /** fa fa-xxx / # -> 若依 svg 图标名 */
    private String toSvgIcon(String icon)
    {
        if (icon == null || "#".equals(icon) || icon.trim().isEmpty())
        {
            return "";
        }
        String i = icon.trim();
        if (i.startsWith("fa fa-"))
        {
            String key = i.substring(6);
            Map<String, String> map = new LinkedHashMap<String, String>();
            map.put("gear", "system");
            map.put("user-o", "user");
            map.put("user-secret", "peoples");
            map.put("th-list", "menu");
            map.put("outdent", "tree");
            map.put("address-card-o", "education");
            map.put("bookmark-o", "dict");
            map.put("sun-o", "system");
            map.put("bullhorn", "message");
            map.put("pencil-square-o", "log");
            map.put("video-camera", "monitor");
            map.put("bars", "tool");
            map.put("location-arrow", "link");
            return map.containsKey(key) ? map.get(key) : key;
        }
        return i;
    }

    /** system:user:view -> system:user:list */
    private String toVue3Perms(String perms)
    {
        return perms == null ? "" : perms.replace(":view", ":list");
    }

    /** 路由 VO */
    public static class RouterVo
    {
        private String name;
        private String path;
        private String component;
        private String redirect;
        private boolean hidden = false;
        private MetaVo meta;
        private List<RouterVo> children;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
        public String getComponent() { return component; }
        public void setComponent(String component) { this.component = component; }
        public String getRedirect() { return redirect; }
        public void setRedirect(String redirect) { this.redirect = redirect; }
        public boolean getHidden() { return hidden; }
        public void setHidden(boolean hidden) { this.hidden = hidden; }
        public MetaVo getMeta() { return meta; }
        public void setMeta(MetaVo meta) { this.meta = meta; }
        public List<RouterVo> getChildren() { return children; }
        public void setChildren(List<RouterVo> children) { this.children = children; }
    }

    /** 路由元信息 VO */
    public static class MetaVo
    {
        private String title;
        private String icon;
        private String perms;
        private String link;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }
        public String getPerms() { return perms; }
        public void setPerms(String perms) { this.perms = perms; }
        public String getLink() { return link; }
        public void setLink(String link) { this.link = link; }
    }
}
