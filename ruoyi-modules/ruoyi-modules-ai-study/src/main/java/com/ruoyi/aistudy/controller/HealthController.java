package com.ruoyi.aistudy.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.domain.AjaxResult;

import java.util.HashMap;
import java.util.Map;

/**
 * 健康检查控制器
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/health")
public class HealthController
{
    /**
     * 健康检查
     */
    @GetMapping("/check")
    public AjaxResult healthCheck()
    {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("service", "ruoyi-ai-study");
        data.put("port", 9209);
        data.put("timestamp", System.currentTimeMillis());
        
        return AjaxResult.success("AI学习计划模块运行正常", data);
    }

    /**
     * 服务信息
     */
    @GetMapping("/info")
    public AjaxResult serviceInfo()
    {
        Map<String, Object> info = new HashMap<>();
        info.put("serviceName", "AI学习计划生成模块");
        info.put("version", "3.6.6");
        info.put("description", "基于DeepSeek AI的智能学习计划生成系统");
        info.put("features", new String[]{
            "AI学习计划生成",
            "用户档案管理", 
            "定时邮件推送",
            "学习进度跟踪"
        });
        
        return AjaxResult.success(info);
    }
}