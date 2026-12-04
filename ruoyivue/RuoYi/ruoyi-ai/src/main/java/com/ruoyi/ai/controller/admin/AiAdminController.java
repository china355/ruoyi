package com.ruoyi.ai.controller.admin;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.ai.controller.AiBaseController;
import com.ruoyi.ai.domain.AiAgentConfig;
import com.ruoyi.ai.domain.AiGenerateTask;
import com.ruoyi.ai.domain.AiKnowledgeChapter;
import com.ruoyi.ai.domain.AiKnowledgeCourse;
import com.ruoyi.ai.domain.AiKnowledgeDoc;
import com.ruoyi.ai.domain.AiKnowledgePoint;
import com.ruoyi.ai.domain.AiModelConfig;
import com.ruoyi.ai.domain.AiPathTemplate;
import com.ruoyi.ai.domain.AiPromptTemplate;
import com.ruoyi.ai.domain.AiQuestion;
import com.ruoyi.ai.domain.AiResource;
import com.ruoyi.ai.service.AiAdminService;

/**
 * 后台 AI 业务管理接口（仅管理员）。
 * 密钥永不经任何接口输出：secret-status 只返回是否已配置。
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai/admin")
public class AiAdminController extends AiBaseController
{
    @Autowired
    private AiAdminService adminService;

    private final ObjectMapper mapper = new ObjectMapper();

    /** 管理员校验：未登录返回 401，非管理员返回 403，校验通过返回用户 */
    private SysUser requireAdmin(HttpServletRequest request, AjaxResult[] err)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            err[0] = unauthorized();
            return null;
        }
        if (!authHelper.isAdmin(user))
        {
            err[0] = forbidden();
            return null;
        }
        return user;
    }

    // ---------- 数据看板 ----------

    @GetMapping("/dashboard")
    public AjaxResult dashboard(HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        return AjaxResult.success(adminService.dashboard());
    }

    // ---------- 智能体配置 ----------

    @GetMapping("/agent")
    public TableDataInfo agentList(AiAgentConfig query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.agentViews(adminService.agentList(query)));
    }

    @GetMapping("/agent/{id}")
    public AjaxResult agentGet(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        AiAgentConfig c = adminService.agentGet(id);
        return c == null ? AjaxResult.error("智能体不存在") : AjaxResult.success(adminService.agentView(c));
    }

    @PostMapping("/agent")
    public AjaxResult agentAdd(@RequestBody AiAgentConfig config, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.agentAdd(config, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/agent")
    public AjaxResult agentUpdate(@RequestBody AiAgentConfig config, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.agentUpdate(config);
        return AjaxResult.success();
    }

    @DeleteMapping("/agent/{id}")
    public AjaxResult agentDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.agentDelete(id);
        return AjaxResult.success();
    }

    // ---------- 提示词模板 ----------

    @GetMapping("/prompt")
    public TableDataInfo promptList(AiPromptTemplate query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.promptList(query));
    }

    @GetMapping("/prompt/{id}")
    public AjaxResult promptGet(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        AiPromptTemplate t = adminService.promptGet(id);
        return t == null ? AjaxResult.error("模板不存在") : AjaxResult.success(t);
    }

    @PostMapping("/prompt")
    public AjaxResult promptAdd(@RequestBody AiPromptTemplate template, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.promptAdd(template, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/prompt")
    public AjaxResult promptUpdate(@RequestBody AiPromptTemplate template, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.promptUpdate(template);
        return AjaxResult.success();
    }

    @DeleteMapping("/prompt/{id}")
    public AjaxResult promptDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.promptDelete(id);
        return AjaxResult.success();
    }

    // ---------- 模型参数与密钥状态 ----------

    @GetMapping("/model-config")
    public AjaxResult modelConfigGet(HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        return AjaxResult.success(adminService.modelConfigGet());
    }

    @PutMapping("/model-config")
    public AjaxResult modelConfigUpdate(@RequestBody AiModelConfig config, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        try
        {
            adminService.modelConfigUpdate(config);
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @GetMapping("/secret-status")
    public AjaxResult secretStatus(HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        return AjaxResult.success(adminService.secretStatus());
    }

    // ---------- 知识库：课程 / 章节 / 知识点 ----------

    @GetMapping("/knowledge/course")
    public TableDataInfo courseList(AiKnowledgeCourse query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.courseList(query));
    }

    @PostMapping("/knowledge/course")
    public AjaxResult courseAdd(@RequestBody AiKnowledgeCourse course, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.courseAdd(course, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/knowledge/course")
    public AjaxResult courseUpdate(@RequestBody AiKnowledgeCourse course, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.courseUpdate(course);
        return AjaxResult.success();
    }

    @DeleteMapping("/knowledge/course/{id}")
    public AjaxResult courseDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.courseDelete(id);
        return AjaxResult.success();
    }

    @GetMapping("/knowledge/chapter")
    public TableDataInfo chapterList(AiKnowledgeChapter query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.chapterList(query));
    }

    @PostMapping("/knowledge/chapter")
    public AjaxResult chapterAdd(@RequestBody AiKnowledgeChapter chapter, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.chapterAdd(chapter, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/knowledge/chapter")
    public AjaxResult chapterUpdate(@RequestBody AiKnowledgeChapter chapter, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.chapterUpdate(chapter);
        return AjaxResult.success();
    }

    @DeleteMapping("/knowledge/chapter/{id}")
    public AjaxResult chapterDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.chapterDelete(id);
        return AjaxResult.success();
    }

    @GetMapping("/knowledge/point")
    public TableDataInfo pointList(AiKnowledgePoint query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.pointList(query));
    }

    @PostMapping("/knowledge/point")
    public AjaxResult pointAdd(@RequestBody AiKnowledgePoint point, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.pointAdd(point, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/knowledge/point")
    public AjaxResult pointUpdate(@RequestBody AiKnowledgePoint point, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.pointUpdate(point);
        return AjaxResult.success();
    }

    @DeleteMapping("/knowledge/point/{id}")
    public AjaxResult pointDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.pointDelete(id);
        return AjaxResult.success();
    }

    // ---------- 知识库文档 ----------

    @GetMapping("/knowledge/doc")
    public TableDataInfo docList(AiKnowledgeDoc query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.docList(query));
    }

    @PostMapping("/knowledge/doc")
    public AjaxResult docUpload(@RequestParam("file") MultipartFile file,
            @RequestParam("pointId") Long pointId, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        if (file == null || file.isEmpty())
        {
            return AjaxResult.error("请选择文件");
        }
        try
        {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (content.length() > 200000)
            {
                content = content.substring(0, 200000);
            }
            AiKnowledgeDoc doc = new AiKnowledgeDoc();
            doc.setPointId(pointId);
            doc.setTitle(file.getOriginalFilename());
            doc.setContent(content);
            adminService.docAdd(doc, user.getLoginName());
            return AjaxResult.success();
        }
        catch (Exception e)
        {
            return AjaxResult.error("文件读取失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/knowledge/doc/{id}")
    public AjaxResult docDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.docDelete(id);
        return AjaxResult.success();
    }

    // ---------- 资源审核与管理 ----------

    @GetMapping("/resource/audit")
    public TableDataInfo auditList(AiResource query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.auditList(query));
    }

    @PostMapping("/resource/{id}/approve")
    public AjaxResult approve(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        try
        {
            adminService.approve(id, user.getLoginName());
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PostMapping("/resource/{id}/reject")
    public AjaxResult reject(@PathVariable("id") Long id, @RequestBody Map<String, Object> body,
            HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        String reason = body.get("reason") == null ? "" : String.valueOf(body.get("reason"));
        if (reason.isBlank())
        {
            return AjaxResult.error("驳回理由不能为空");
        }
        try
        {
            adminService.reject(id, reason, user.getLoginName());
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @GetMapping("/resource")
    public TableDataInfo resourceList(AiResource query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.resourceList(query));
    }

    @DeleteMapping("/resource/{id}")
    public AjaxResult resourceDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.resourceDelete(id);
        return AjaxResult.success();
    }

    @PostMapping("/resource/{id}/offline")
    public AjaxResult resourceOffline(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        try
        {
            adminService.resourceOffline(id, user.getLoginName());
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    // ---------- 路径模板 ----------

    @GetMapping("/path-template")
    public TableDataInfo templateList(AiPathTemplate query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.templateList(query));
    }

    @GetMapping("/path-template/{id}")
    public AjaxResult templateGet(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        AiPathTemplate t = adminService.templateGet(id);
        return t == null ? AjaxResult.error("模板不存在") : AjaxResult.success(t);
    }

    @PostMapping("/path-template")
    public AjaxResult templateAdd(@RequestBody AiPathTemplate template, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.templateAdd(template, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/path-template")
    public AjaxResult templateUpdate(@RequestBody AiPathTemplate template, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.templateUpdate(template);
        return AjaxResult.success();
    }

    @DeleteMapping("/path-template/{id}")
    public AjaxResult templateDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.templateDelete(id);
        return AjaxResult.success();
    }

    // ---------- 题库 ----------

    @GetMapping("/question")
    public TableDataInfo questionList(AiQuestion query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.questionList(query));
    }

    @GetMapping("/question/{id}")
    public AjaxResult questionGet(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        AiQuestion q = adminService.questionGet(id);
        return q == null ? AjaxResult.error("题目不存在") : AjaxResult.success(q);
    }

    @PostMapping("/question")
    public AjaxResult questionAdd(@RequestBody AiQuestion question, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        adminService.questionAdd(question, user.getLoginName());
        return AjaxResult.success();
    }

    @PutMapping("/question")
    public AjaxResult questionUpdate(@RequestBody AiQuestion question, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.questionUpdate(question);
        return AjaxResult.success();
    }

    @DeleteMapping("/question/{id}")
    public AjaxResult questionDelete(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        adminService.questionDelete(id);
        return AjaxResult.success();
    }

    @PostMapping("/question/import")
    public AjaxResult questionImport(@RequestParam("file") MultipartFile file, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        SysUser user = requireAdmin(request, err);
        if (user == null)
        {
            return err[0];
        }
        if (file == null || file.isEmpty())
        {
            return AjaxResult.error("请选择文件");
        }
        try
        {
            List<AiQuestion> list = mapper.readValue(file.getBytes(), new TypeReference<List<AiQuestion>>()
            {
            });
            int n = adminService.questionImport(list, user.getLoginName());
            return AjaxResult.success(Map.of("count", n));
        }
        catch (Exception e)
        {
            return AjaxResult.error("文件解析失败：" + e.getMessage());
        }
    }

    // ---------- 任务监控与统计 ----------

    @GetMapping("/task-monitor")
    public TableDataInfo taskMonitor(AiGenerateTask query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            return deniedTable();
        }
        startPage();
        return getDataTable(adminService.taskMonitorList(query));
    }

    @PostMapping("/task/{id}/retry")
    public AjaxResult taskRetry(@PathVariable("id") Long id, HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        try
        {
            adminService.taskRetry(id);
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @GetMapping("/behavior")
    public AjaxResult behavior(HttpServletRequest request)
    {
        AjaxResult[] err = new AjaxResult[1];
        if (requireAdmin(request, err) == null)
        {
            return err[0];
        }
        return AjaxResult.success(adminService.behavior());
    }

    @GetMapping("/api-stats")
    public Map<String, Object> apiStats(com.ruoyi.ai.domain.AiApiCallLog query, HttpServletRequest request)
    {
        if (!isAdminRequest(request))
        {
            Map<String, Object> denied = new LinkedHashMap<>();
            denied.put("code", 403);
            denied.put("msg", "无权限访问");
            denied.put("total", 0);
            denied.put("rows", List.of());
            return denied;
        }
        startPage();
        TableDataInfo info = getDataTable(adminService.apiLogList(query));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("code", info.getCode());
        out.put("msg", info.getMsg());
        out.put("total", info.getTotal());
        out.put("rows", info.getRows());
        out.put("summary", adminService.apiStatsSummary());
        return out;
    }

    // ---------- 内部工具 ----------

    private boolean isAdminRequest(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        return user != null && authHelper.isAdmin(user);
    }

    private TableDataInfo deniedTable()
    {
        TableDataInfo info = new TableDataInfo();
        info.setCode(403);
        info.setMsg("无权限访问");
        info.setTotal(0);
        info.setRows(List.of());
        return info;
    }
}
