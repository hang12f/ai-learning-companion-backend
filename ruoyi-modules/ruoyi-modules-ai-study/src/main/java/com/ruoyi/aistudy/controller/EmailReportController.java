package com.ruoyi.aistudy.controller;

import com.ruoyi.aistudy.service.EmailReportService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 邮件报告控制器
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@RestController
@RequestMapping("/email-report")
public class EmailReportController extends BaseController
{
    @Autowired
    private EmailReportService emailReportService;

    /**
     * 手动发送学习报告邮件
     */
    @RequiresPermissions("aistudy:email:send")
    @Log(title = "发送学习报告邮件", businessType = BusinessType.OTHER)
    @PostMapping("/send")
    public AjaxResult sendStudyReport(@RequestBody SendEmailRequest request)
    {
        boolean success = emailReportService.sendStudyReportManually(
            request.getUserId(), request.getTargetEmail());
        
        if (success)
        {
            return success("邮件发送成功");
        }
        else
        {
            return error("邮件发送失败，请检查用户信息和邮箱地址");
        }
    }

    /**
     * 立即执行定时邮件推送任务（测试用）
     */
    @RequiresPermissions("aistudy:email:schedule")
    @Log(title = "执行定时邮件推送", businessType = BusinessType.OTHER)
    @PostMapping("/schedule-now")
    public AjaxResult executeScheduledTask()
    {
        try
        {
            emailReportService.sendDailyStudyReport();
            return success("定时邮件推送任务执行成功");
        }
        catch (Exception e)
        {
            return error("定时邮件推送任务执行失败：" + e.getMessage());
        }
    }

    /**
     * 发送邮件请求对象
     */
    public static class SendEmailRequest
    {
        /** 用户ID */
        private Long userId;
        
        /** 目标邮箱 */
        private String targetEmail;

        public Long getUserId()
        {
            return userId;
        }

        public void setUserId(Long userId)
        {
            this.userId = userId;
        }

        public String getTargetEmail()
        {
            return targetEmail;
        }

        public void setTargetEmail(String targetEmail)
        {
            this.targetEmail = targetEmail;
        }
    }
}