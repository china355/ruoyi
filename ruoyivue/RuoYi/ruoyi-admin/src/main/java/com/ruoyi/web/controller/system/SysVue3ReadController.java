package com.ruoyi.web.controller.system;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.Ztree;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysDictType;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.VueTokenUtils;
import com.ruoyi.framework.web.domain.Server;
import com.ruoyi.framework.web.service.CacheService;
import com.ruoyi.generator.domain.GenTable;
import com.ruoyi.generator.domain.GenTableColumn;
import com.ruoyi.generator.service.IGenTableColumnService;
import com.ruoyi.generator.service.IGenTableService;
import com.ruoyi.quartz.domain.SysJob;
import com.ruoyi.quartz.domain.SysJobLog;
import com.ruoyi.quartz.service.ISysJobLogService;
import com.ruoyi.quartz.service.ISysJobService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysLogininfor;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.domain.SysOperLog;
import com.ruoyi.system.domain.SysPost;
import com.ruoyi.system.domain.SysUserOnline;
import com.ruoyi.system.mapper.SysMenuMapper;
import com.ruoyi.system.service.ISysConfigService;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysDictTypeService;
import com.ruoyi.system.service.ISysLogininforService;
import com.ruoyi.system.service.ISysMenuService;
import com.ruoyi.system.service.ISysNoticeReadService;
import com.ruoyi.system.service.ISysNoticeService;
import com.ruoyi.system.service.ISysOperLogService;
import com.ruoyi.system.service.ISysPostService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserOnlineService;
import com.ruoyi.system.service.ISysUserService;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Vue3 前端读取接口适配层。
 *
 * 后端为 Shiro 单体版，列表接口多为 POST 且部分只返回裸 List；
 * RuoYi-Vue3 前端统一用 GET 读取，并按 code/rows/total/data 解析。
 * 本控制器只做读取适配，不替代原有单体页面接口。
 */
@RestController
public class SysVue3ReadController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ISysPostService postService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    private ISysDictDataService dictDataService;

    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    private ISysNoticeReadService noticeReadService;

    @Autowired
    private ISysOperLogService operLogService;

    @Autowired
    private ISysLogininforService logininforService;

    @Autowired
    private ISysUserOnlineService userOnlineService;

    @Autowired
    private ISysJobService jobService;

    @Autowired
    private ISysJobLogService jobLogService;

    @Autowired
    private IGenTableService genTableService;

    @Autowired
    private IGenTableColumnService genTableColumnService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private CacheService cacheService;

    /** 用户管理 */
    @GetMapping("/system/user/list")
    public AjaxResult listUsers(SysUser user, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(userService.selectUserList(user));
    }

    /** 菜单管理 */
    @GetMapping("/system/menu/list")
    public AjaxResult listMenus(SysMenu menu, HttpServletRequest request)
    {
        SysUser current = getUserByToken(request);
        if (current == null)
        {
            return unauthorized();
        }
        return pageResult(menuService.selectMenuList(menu, current.getUserId()));
    }

    /** 部门管理 */
    @GetMapping("/system/dept/list")
    public AjaxResult listDepts(SysDept dept, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return pageResult(deptService.selectDeptList(dept));
    }

    /** 岗位管理 */
    @GetMapping("/system/post/list")
    public AjaxResult listPosts(SysPost post, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(postService.selectPostList(post));
    }

    /** 字典类型管理（Vue3 路径 /system/dict/type/list -> 后端 /system/dict/list） */
    @GetMapping("/system/dict/type/list")
    public AjaxResult listDictTypes(SysDictType dictType, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(dictTypeService.selectDictTypeList(dictType));
    }

    /** 字典数据列表（字典详情抽屉使用） */
    @GetMapping("/system/dict/data/list")
    public AjaxResult listDictData(SysDictData dictData, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(dictDataService.selectDictDataList(dictData));
    }

    /** 参数设置 */
    @GetMapping("/system/config/list")
    public AjaxResult listConfigs(SysConfig config, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(configService.selectConfigList(config));
    }

    /** 通知公告 */
    @GetMapping("/system/notice/list")
    public AjaxResult listNotices(SysNotice notice, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(noticeService.selectNoticeList(notice));
    }

    /** 公告已读用户列表 */
    @GetMapping("/system/notice/readUsers/list")
    public AjaxResult listNoticeReadUsers(@RequestParam Long noticeId,
            @RequestParam(required = false) String searchValue, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(noticeReadService.selectReadUsersByNoticeId(noticeId, searchValue));
    }

    /** 操作日志 */
    @GetMapping("/monitor/operlog/list")
    public AjaxResult listOperlogs(SysOperLog operLog, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(operLogService.selectOperLogList(operLog));
    }

    /** 登录日志 */
    @GetMapping("/monitor/logininfor/list")
    public AjaxResult listLogininfors(SysLogininfor logininfor, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(logininforService.selectLogininforList(logininfor));
    }

    /** 在线用户 */
    @GetMapping("/monitor/online/list")
    public AjaxResult listOnlineUsers(SysUserOnline userOnline, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(userOnlineService.selectUserOnlineList(userOnline));
    }

    /** 定时任务 */
    @GetMapping("/monitor/job/list")
    public AjaxResult listJobs(SysJob job, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(jobService.selectJobList(job));
    }

    /** 代码生成：已导入表 */
    @GetMapping("/tool/gen/list")
    public AjaxResult listGenTables(GenTable genTable, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(genTableService.selectGenTableList(genTable));
    }

    /** 代码生成：数据库表 */
    @GetMapping("/tool/gen/db/list")
    public AjaxResult listDbTables(GenTable genTable, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(genTableService.selectDbTableList(genTable));
    }

    /** 用户管理：部门下拉树（Vue3 需要 id/label/children） */
    @GetMapping("/system/user/deptTree")
    public AjaxResult deptTree(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(buildDeptTree(deptService.selectDeptList(new SysDept())));
    }

    /** 根据参数键名查询参数值（Vue3 从 msg 读取） */
    @GetMapping("/system/config/configKey/{configKey}")
    public AjaxResult getConfigKey(@PathVariable("configKey") String configKey, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(configService.selectConfigByKey(configKey));
    }

    /** 用户详情 */
    @GetMapping("/system/user/{userId}")
    public AjaxResult getUser(@PathVariable("userId") Long userId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(userService.selectUserById(userId));
    }

    /** 角色详情 */
    @GetMapping("/system/role/{roleId}")
    public AjaxResult getRole(@PathVariable("roleId") Long roleId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(roleService.selectRoleById(roleId));
    }

    /** 部门详情 */
    @GetMapping("/system/dept/{deptId}")
    public AjaxResult getDept(@PathVariable("deptId") Long deptId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(deptService.selectDeptById(deptId));
    }

    /** 岗位详情 */
    @GetMapping("/system/post/{postId}")
    public AjaxResult getPost(@PathVariable("postId") Long postId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(postService.selectPostById(postId));
    }

    /** 参数详情 */
    @GetMapping("/system/config/{configId}")
    public AjaxResult getConfig(@PathVariable("configId") Long configId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(configService.selectConfigById(configId));
    }

    /** 公告详情 */
    @GetMapping("/system/notice/{noticeId}")
    public AjaxResult getNotice(@PathVariable("noticeId") Long noticeId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(noticeService.selectNoticeById(noticeId));
    }

    /** 字典类型详情 */
    @GetMapping("/system/dict/type/{dictId}")
    public AjaxResult getDictType(@PathVariable("dictId") Long dictId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(dictTypeService.selectDictTypeById(dictId));
    }

    /** 字典数据详情 */
    @GetMapping("/system/dict/data/{dictCode}")
    public AjaxResult getDictData(@PathVariable("dictCode") Long dictCode, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(dictDataService.selectDictDataById(dictCode));
    }

    /** 定时任务详情 */
    @GetMapping("/monitor/job/{jobId}")
    public AjaxResult getJob(@PathVariable("jobId") Long jobId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(jobService.selectJobById(jobId));
    }

    /** 代码生成表详情 */
    @GetMapping("/tool/gen/{tableId}")
    public AjaxResult getGenTable(@PathVariable("tableId") Long tableId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        GenTable table;
        try
        {
            table = genTableService.selectGenTableById(tableId);
        }
        catch (Exception e)
        {
            return AjaxResult.error("代码生成表不存在");
        }
        if (table == null)
        {
            return AjaxResult.error("代码生成表不存在");
        }
        GenTableColumn columnQuery = new GenTableColumn();
        columnQuery.setTableId(tableId);
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("info", table);
        data.put("rows", genTableColumnService.selectGenTableColumnListByTableId(columnQuery));
        data.put("tables", genTableService.selectGenTableAll());
        return AjaxResult.success(data);
    }

    /** 菜单下拉树 */
    @GetMapping("/system/menu/treeselect")
    public AjaxResult menuTreeselect(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        SysUser current = getUserByToken(request);
        return AjaxResult.success(buildMenuTree(menuService.selectMenuAll(current.getUserId())));
    }

    /** 角色菜单树：menus + checkedKeys */
    @GetMapping("/system/menu/roleMenuTreeselect/{roleId}")
    public AjaxResult roleMenuTreeselect(@PathVariable("roleId") Long roleId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        SysUser current = getUserByToken(request);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("menus", buildMenuTree(menuService.selectMenuAll(current.getUserId())));
        ajax.put("checkedKeys", menuMapper.selectMenuTree(roleId));
        return ajax;
    }

    /** 角色部门树：depts + checkedKeys */
    @GetMapping("/system/role/deptTree/{roleId}")
    public AjaxResult roleDeptTree(@PathVariable("roleId") Long roleId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        SysRole role = new SysRole();
        role.setRoleId(roleId);
        List<Ztree> ztrees = deptService.roleDeptTreeData(role);
        List<Long> checkedKeys = new ArrayList<Long>();
        for (Ztree ztree : ztrees)
        {
            if (ztree.isChecked())
            {
                checkedKeys.add(ztree.getId());
            }
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("depts", buildDeptTreeFromZtree(ztrees));
        ajax.put("checkedKeys", checkedKeys);
        return ajax;
    }

    /** 部门列表（排除指定部门及其子节点） */
    @GetMapping("/system/dept/list/exclude/{deptId}")
    public AjaxResult listDeptsExcludeChild(@PathVariable("deptId") Long deptId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        List<SysDept> all = deptService.selectDeptList(new SysDept());
        Set<Long> excluded = new java.util.HashSet<Long>();
        collectDeptIds(all, deptId, excluded);
        List<SysDept> result = new ArrayList<SysDept>();
        for (SysDept dept : all)
        {
            if (!excluded.contains(dept.getDeptId()))
            {
                result.add(dept);
            }
        }
        return AjaxResult.success(result);
    }

    /** 字典类型下拉列表 */
    @GetMapping("/system/dict/type/optionselect")
    public AjaxResult dictTypeOptionSelect(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(dictTypeService.selectDictTypeAll());
    }

    /** 角色已分配用户列表 */
    @GetMapping("/system/role/authUser/allocatedList")
    public AjaxResult allocatedUsers(SysUser user, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(userService.selectAllocatedList(user));
    }

    /** 角色未分配用户列表 */
    @GetMapping("/system/role/authUser/unallocatedList")
    public AjaxResult unallocatedUsers(SysUser user, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(userService.selectUnallocatedList(user));
    }

    /** 用户授权角色信息 */
    @GetMapping("/system/user/authRole/json/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", userService.selectUserById(userId));
        ajax.put("roles", roleService.selectRolesByUserId(userId));
        return ajax;
    }

    /** 定时任务日志 */
    @GetMapping("/monitor/jobLog/list")
    public AjaxResult listJobLogs(SysJobLog jobLog, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        startPage();
        return pageResult(jobLogService.selectJobLogList(jobLog));
    }

    /** 服务监控 JSON 接口（原 /monitor/server 返回 Thymeleaf 页面） */
    @GetMapping("/monitor/server/json")
    public AjaxResult getServer(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        try
        {
            Server server = new Server();
            server.copyTo();
            return AjaxResult.success(server);
        }
        catch (Exception e)
        {
            return AjaxResult.error("获取服务器信息失败：" + e.getMessage());
        }
    }

    /** 缓存监控 JSON 接口（原 /monitor/cache 返回 Thymeleaf 页面） */
    @GetMapping("/monitor/cache/info")
    public AjaxResult getCacheInfo(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        String[] cacheNames = cacheService.getCacheNames();
        Map<String, Object> info = new LinkedHashMap<String, Object>();
        info.put("redis_version", "-");
        info.put("redis_mode", "standalone");
        info.put("tcp_port", "-");
        info.put("connected_clients", 0);
        info.put("uptime_in_days", 0);
        info.put("used_memory_human", "0");
        info.put("used_cpu_user_children", "0");
        info.put("maxmemory_human", "0");
        info.put("aof_enabled", "0");
        info.put("rdb_last_bgsave_status", "-");
        info.put("instantaneous_input_kbps", 0);
        info.put("instantaneous_output_kbps", 0);

        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("info", info);
        data.put("dbSize", cacheNames == null ? 0 : cacheNames.length);
        data.put("commandStats", new Object[0]);
        data.put("cacheNames", cacheNames == null ? new String[0] : cacheNames);
        return AjaxResult.success(data);
    }

    /** 缓存名称列表 */
    @GetMapping("/monitor/cache/getNames")
    public AjaxResult getCacheNames(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(cacheService.getCacheNames());
    }

    /** 缓存键名列表 */
    @GetMapping("/monitor/cache/getKeys/{cacheName}")
    public AjaxResult getCacheKeys(@PathVariable("cacheName") String cacheName, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(cacheService.getCacheKeys(cacheName));
    }

    /** 缓存内容 */
    @GetMapping("/monitor/cache/getValue/{cacheName}/{cacheKey}")
    public AjaxResult getCacheValue(@PathVariable("cacheName") String cacheName,
            @PathVariable("cacheKey") String cacheKey, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        return AjaxResult.success(cacheService.getCacheValue(cacheName, cacheKey));
    }

    /** 清理指定缓存名称 */
    @DeleteMapping("/monitor/cache/clearCacheName/{cacheName}")
    public AjaxResult clearCacheName(@PathVariable("cacheName") String cacheName, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        cacheService.clearCacheName(cacheName);
        return AjaxResult.success();
    }

    /** 清理指定缓存键（前端只传 key，遍历所有缓存名称清理） */
    @DeleteMapping("/monitor/cache/clearCacheKey/{cacheKey}")
    public AjaxResult clearCacheKey(@PathVariable("cacheKey") String cacheKey, HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        String[] cacheNames = cacheService.getCacheNames();
        if (cacheNames != null)
        {
            for (String cacheName : cacheNames)
            {
                cacheService.clearCacheKey(cacheName, cacheKey);
            }
        }
        return AjaxResult.success();
    }

    /** 清理全部缓存 */
    @DeleteMapping("/monitor/cache/clearCacheAll")
    public AjaxResult clearCacheAll(HttpServletRequest request)
    {
        AjaxResult access = checkAccess(request);
        if (access != null)
        {
            return access;
        }
        cacheService.clearAll();
        return AjaxResult.success();
    }

    /** 从部门列表构建 Vue3 树节点 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildDeptTree(List<SysDept> depts)
    {
        List<Map<String, Object>> all = new ArrayList<Map<String, Object>>();
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<Long, Map<String, Object>>();
        for (SysDept dept : depts)
        {
            Map<String, Object> node = new LinkedHashMap<String, Object>();
            node.put("id", dept.getDeptId());
            node.put("label", dept.getDeptName());
            node.put("disabled", "1".equals(dept.getStatus()));
            node.put("children", new ArrayList<Map<String, Object>>());
            all.add(node);
            nodeMap.put(dept.getDeptId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<Map<String, Object>>();
        for (SysDept dept : depts)
        {
            Map<String, Object> node = nodeMap.get(dept.getDeptId());
            Long parentId = dept.getParentId();
            if (parentId == null || parentId.longValue() == 0 || !nodeMap.containsKey(parentId))
            {
                roots.add(node);
            }
            else
            {
                ((List<Map<String, Object>>) nodeMap.get(parentId).get("children")).add(node);
            }
        }
        return roots;
    }

    /** 从 Shiro Ztree 构建 Vue3 树节点 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildDeptTreeFromZtree(List<Ztree> ztrees)
    {
        List<Map<String, Object>> all = new ArrayList<Map<String, Object>>();
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<Long, Map<String, Object>>();
        for (Ztree ztree : ztrees)
        {
            Map<String, Object> node = new LinkedHashMap<String, Object>();
            node.put("id", ztree.getId());
            node.put("label", ztree.getName());
            node.put("checked", ztree.isChecked());
            node.put("children", new ArrayList<Map<String, Object>>());
            all.add(node);
            nodeMap.put(ztree.getId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<Map<String, Object>>();
        for (Ztree ztree : ztrees)
        {
            Map<String, Object> node = nodeMap.get(ztree.getId());
            Long parentId = ztree.getpId();
            if (parentId == null || parentId.longValue() == 0 || !nodeMap.containsKey(parentId))
            {
                roots.add(node);
            }
            else
            {
                ((List<Map<String, Object>>) nodeMap.get(parentId).get("children")).add(node);
            }
        }
        return roots;
    }

    /** 从菜单列表构建 Vue3 树节点（排除按钮） */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildMenuTree(List<SysMenu> menus)
    {
        List<Map<String, Object>> all = new ArrayList<Map<String, Object>>();
        Map<Long, Map<String, Object>> nodeMap = new LinkedHashMap<Long, Map<String, Object>>();
        for (SysMenu menu : menus)
        {
            if ("F".equals(menu.getMenuType()))
            {
                continue;
            }
            Map<String, Object> node = new LinkedHashMap<String, Object>();
            node.put("id", menu.getMenuId());
            node.put("label", menu.getMenuName());
            node.put("children", new ArrayList<Map<String, Object>>());
            all.add(node);
            nodeMap.put(menu.getMenuId(), node);
        }
        List<Map<String, Object>> roots = new ArrayList<Map<String, Object>>();
        for (SysMenu menu : menus)
        {
            Map<String, Object> node = nodeMap.get(menu.getMenuId());
            if (node == null)
            {
                continue;
            }
            Long parentId = menu.getParentId();
            if (parentId == null || parentId.longValue() == 0 || !nodeMap.containsKey(parentId))
            {
                roots.add(node);
            }
            else
            {
                ((List<Map<String, Object>>) nodeMap.get(parentId).get("children")).add(node);
            }
        }
        return roots;
    }

    /** 收集部门及其所有子节点 ID */
    private void collectDeptIds(List<SysDept> depts, Long deptId, Set<Long> result)
    {
        result.add(deptId);
        for (SysDept dept : depts)
        {
            if (deptId.equals(dept.getParentId()))
            {
                collectDeptIds(depts, dept.getDeptId(), result);
            }
        }
    }

    /** 从请求头 Bearer Token 解析用户 */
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

    /** 校验 token 与对应菜单权限，返回 null 表示通过 */
    private AjaxResult checkAccess(HttpServletRequest request)
    {
        SysUser current = getUserByToken(request);
        if (current == null)
        {
            return unauthorized();
        }
        String perms = resolvePerms(request.getRequestURI());
        if (StringUtils.isNotEmpty(perms) && !hasPermi(current, perms))
        {
            return forbidden();
        }
        return null;
    }

    /** 按接口路径匹配原有 Shiro 权限标识 */
    private String resolvePerms(String uri)
    {
        if (uri.startsWith("/system/user")) { return "system:user:list"; }
        if (uri.startsWith("/system/menu")) { return "system:menu:list"; }
        if (uri.startsWith("/system/dept")) { return "system:dept:list"; }
        if (uri.startsWith("/system/post")) { return "system:post:list"; }
        if (uri.startsWith("/system/dict")) { return "system:dict:list"; }
        if (uri.startsWith("/system/config")) { return "system:config:list"; }
        if (uri.startsWith("/system/notice")) { return "system:notice:list"; }
        if (uri.startsWith("/monitor/operlog")) { return "monitor:operlog:list"; }
        if (uri.startsWith("/monitor/logininfor")) { return "monitor:logininfor:list"; }
        if (uri.startsWith("/monitor/online")) { return "monitor:online:list"; }
        if (uri.startsWith("/monitor/job")) { return "monitor:job:list"; }
        if (uri.startsWith("/monitor/server")) { return "monitor:server:view"; }
        if (uri.startsWith("/monitor/cache")) { return "monitor:cache:view"; }
        if (uri.startsWith("/tool/gen")) { return "tool:gen:list"; }
        return null;
    }

    private boolean hasPermi(SysUser user, String perms)
    {
        if (user.isAdmin())
        {
            return true;
        }
        Set<String> permsSet = menuService.selectPermsByUserId(user.getUserId());
        return permsSet != null && (permsSet.contains("*:*:*") || permsSet.contains(perms));
    }

    private AjaxResult unauthorized()
    {
        AjaxResult ajax = AjaxResult.error("未登录或登录已过期");
        ajax.put("code", 401);
        return ajax;
    }

    private AjaxResult forbidden()
    {
        AjaxResult ajax = AjaxResult.error("没有访问权限");
        ajax.put("code", 403);
        return ajax;
    }

    /** 同时输出 Vue3 需要的 data / rows / total 三种字段 */
    private AjaxResult pageResult(List<?> list)
    {
        TableDataInfo table = getDataTable(list);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("data", table.getRows());
        ajax.put("rows", table.getRows());
        ajax.put("total", table.getTotal());
        return ajax;
    }
}
