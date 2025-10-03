package com.ruoyi.aistudy.service;

import com.ruoyi.aistudy.domain.StudyPlan;
import com.ruoyi.aistudy.domain.UserProfile;

/**
 * AI学习计划生成服务接口
 * 
 * @author ruoyi
 */
public interface IAiStudyPlanService
{
    /**
     * 为用户生成AI学习计划
     * 
     * @param userId 用户ID
     * @param planDays 计划天数
     * @param planType 计划类型
     * @return 生成的学习计划
     */
    public StudyPlan generateStudyPlanForUser(Long userId, Integer planDays, String planType);

    /**
     * 根据用户档案生成学习计划
     * 
     * @param userProfile 用户档案
     * @param planDays 计划天数
     * @param planType 计划类型
     * @return 生成的学习计划
     */
    public StudyPlan generateStudyPlanByProfile(UserProfile userProfile, Integer planDays, String planType);

    /**
     * 重新生成学习计划
     * 
     * @param planId 原计划ID
     * @return 新的学习计划
     */
    public StudyPlan regenerateStudyPlan(Long planId);

    /**
     * 根据反馈调整学习计划
     * 
     * @param planId 计划ID
     * @param feedback 用户反馈
     * @return 调整后的学习计划
     */
    public StudyPlan adjustStudyPlanByFeedback(Long planId, String feedback);
}