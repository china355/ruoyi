package com.ruoyi.ai.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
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
import com.ruoyi.ai.service.AiPracticeService;
import com.ruoyi.ai.service.AiReportService;

/**
 * 练习测试 / 错题本 / 学习报告接口
 *
 * @author ruoyi-ai
 */
@RestController
@RequestMapping("/ai")
public class AiPracticeController extends AiBaseController
{
    @Autowired
    private AiPracticeService practiceService;

    @Autowired
    private AiReportService reportService;

    /** 组卷：{pointIds, count, difficulty} */
    @PostMapping("/practice/generate")
    public AjaxResult generate(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        List<Long> pointIds = toLongList(body.get("pointIds"));
        int count = toInt(body.get("count"), 5);
        Integer difficulty = body.get("difficulty") == null ? null : toInt(body.get("difficulty"), 1);
        if (pointIds.isEmpty())
        {
            return AjaxResult.error("请选择知识点");
        }
        try
        {
            return AjaxResult.success(practiceService.generatePaper(user.getUserId(), pointIds, count, difficulty));
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 交卷：{paperId, answers:[{questionId, answer}]} */
    @PostMapping("/practice/submit")
    public AjaxResult submit(@RequestBody Map<String, Object> body, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        String paperId = body.get("paperId") == null ? "" : String.valueOf(body.get("paperId"));
        List<Map<String, String>> answers = toAnswers(body.get("answers"));
        Map<String, Object> result = practiceService.submit(user.getUserId(), user.getLoginName(), paperId, answers);
        return AjaxResult.success(result);
    }

    /** 错题本列表（pointId 可选筛选） */
    @GetMapping("/mistakes")
    public AjaxResult mistakes(Long pointId, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        return AjaxResult.success(practiceService.mistakes(user.getUserId(), pointId));
    }

    /** 错题重练：返回不含答案的题目 */
    @PostMapping("/mistake/{id}/retry")
    public AjaxResult retry(@PathVariable("id") Long id, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        try
        {
            return AjaxResult.success(practiceService.retryMistake(user.getUserId(), id));
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 错题标记已掌握 */
    @PostMapping("/mistake/{id}/done")
    public AjaxResult done(@PathVariable("id") Long id, HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        try
        {
            practiceService.markMistakeDone(user.getUserId(), id);
            return AjaxResult.success();
        }
        catch (RuntimeException e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    /** 学习报告（周报口径） */
    @GetMapping("/report/weekly")
    public AjaxResult weekly(HttpServletRequest request)
    {
        SysUser user = currentUser(request);
        if (user == null)
        {
            return unauthorized();
        }
        Map<String, Object> report = new LinkedHashMap<>(reportService.weekly(user.getUserId()));
        report.put("masteryScore", reportService.masteryScore(user.getUserId()));
        return AjaxResult.success(report);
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

    private int toInt(Object o, int def)
    {
        if (o == null)
        {
            return def;
        }
        try
        {
            return Integer.parseInt(String.valueOf(o));
        }
        catch (Exception e)
        {
            return def;
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, String>> toAnswers(Object o)
    {
        List<Map<String, String>> out = new ArrayList<>();
        if (o instanceof List)
        {
            for (Object item : (List<Object>) o)
            {
                if (item instanceof Map)
                {
                    Map<String, String> m = new LinkedHashMap<>();
                    for (Map.Entry<String, Object> e : ((Map<String, Object>) item).entrySet())
                    {
                        m.put(e.getKey(), e.getValue() == null ? "" : String.valueOf(e.getValue()));
                    }
                    out.add(m);
                }
            }
        }
        return out;
    }
}
