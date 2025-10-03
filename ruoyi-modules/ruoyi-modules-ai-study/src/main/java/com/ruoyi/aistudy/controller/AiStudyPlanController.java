package com.ruoyi.aistudy.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.log.annotation.Log;
import com.ruoyi.common.log.enums.BusinessType;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.aistudy.domain.StudyPlan;
import com.ruoyi.aistudy.service.IAiStudyPlanService;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
/**
 * AI学习计划生成控制器
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
@RestController
@RequestMapping("/ai-study")
public class AiStudyPlanController extends BaseController
{
    @Autowired
    private IAiStudyPlanService aiStudyPlanService;

    /**
     * 为用户生成AI学习计划
     */
    @RequiresPermissions("aistudy:plan:generate")
    @Log(title = "AI学习计划生成", businessType = BusinessType.INSERT)
    @PostMapping("/generate/{userId}")
    public AjaxResult generatePlan(@PathVariable("userId") Long userId, 
                                  @RequestBody GeneratePlanRequest request)
    {
        StudyPlan studyPlan = aiStudyPlanService.generateStudyPlanForUser(
            userId, request.getPlanDays(), request.getPlanType());
        
        if (studyPlan != null)
        {
            return success(studyPlan);
        }
        else
        {
            return error("学习计划生成失败，请检查用户档案信息");
        }
    }

    /**
     * 重新生成学习计划
     */
    @RequiresPermissions("aistudy:plan:regenerate")
    @Log(title = "重新生成学习计划", businessType = BusinessType.UPDATE)
    @PostMapping("/regenerate/{planId}")
    public AjaxResult regeneratePlan(@PathVariable("planId") Long planId)
    {
        StudyPlan studyPlan = aiStudyPlanService.regenerateStudyPlan(planId);
        
        if (studyPlan != null)
        {
            return success(studyPlan);
        }
        else
        {
            return error("学习计划重新生成失败");
        }
    }

    /**
     * 根据反馈调整学习计划
     */
    @RequiresPermissions("aistudy:plan:adjust")
    @Log(title = "调整学习计划", businessType = BusinessType.UPDATE)
    @PostMapping("/adjust/{planId}")
    public AjaxResult adjustPlan(@PathVariable("planId") Long planId, 
                                @RequestBody AdjustPlanRequest request)
    {
        StudyPlan studyPlan = aiStudyPlanService.adjustStudyPlanByFeedback(
            planId, request.getFeedback());
        
        if (studyPlan != null)
        {
            return success(studyPlan);
        }
        else
        {
            return error("学习计划调整失败");
        }
    }

    /**
     * 生成学习计划请求对象
     */
    public static class GeneratePlanRequest
    {
        /** 计划天数 */
        private Integer planDays;
        
        /** 计划类型 */
        private String planType;

        public Integer getPlanDays()
        {
            return planDays;
        }

        public void setPlanDays(Integer planDays)
        {
            this.planDays = planDays;
        }

        public String getPlanType()
        {
            return planType;
        }

        public void setPlanType(String planType)
        {
            this.planType = planType;
        }
    }

    /**
     * 调整学习计划请求对象
     */
    public static class AdjustPlanRequest
    {
        /** 用户反馈 */
        private String feedback;

        public String getFeedback()
        {
            return feedback;
        }

        public void setFeedback(String feedback)
        {
            this.feedback = feedback;
        }
    }
}