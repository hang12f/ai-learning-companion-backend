package com.ruoyi.aistudy.service.impl;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.text.SimpleDateFormat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aistudy.domain.DailyTask;
import com.ruoyi.aistudy.domain.StudyPlan;
import com.ruoyi.aistudy.domain.UserProfile;
import com.ruoyi.aistudy.mapper.DailyTaskMapper;
import com.ruoyi.aistudy.mapper.StudyPlanMapper;
import com.ruoyi.aistudy.mapper.UserProfileMapper;
import com.ruoyi.aistudy.service.DeepSeekService;
import com.ruoyi.aistudy.service.IAiStudyPlanService;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AI学习计划生成服务实现
 * 
 * @author ruoyi
 */
@Service
public class AiStudyPlanServiceImpl implements IAiStudyPlanService
{
    private static final Logger log = LoggerFactory.getLogger(AiStudyPlanServiceImpl.class);

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private StudyPlanMapper studyPlanMapper;

    @Autowired
    private DailyTaskMapper dailyTaskMapper;

    @Autowired
    private DeepSeekService deepSeekService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 为用户生成AI学习计划
     * 
     * @param userId 用户ID
     * @param planDays 计划天数
     * @param planType 计划类型
     * @return 生成的学习计划
     */
    @Override
    @Transactional
    public StudyPlan generateStudyPlanForUser(Long userId, Integer planDays, String planType)
    {
        // 获取用户档案
        UserProfile userProfile = userProfileMapper.selectUserProfileByUserId(userId);
        if (userProfile == null)
        {
            log.error("用户档案不存在，userId: {}", userId);
            return null;
        }

        return generateStudyPlanByProfile(userProfile, planDays, planType);
    }

    /**
     * 根据用户档案生成学习计划
     * 
     * @param userProfile 用户档案
     * @param planDays 计划天数
     * @param planType 计划类型
     * @return 生成的学习计划
     */
    @Override
    @Transactional
    public StudyPlan generateStudyPlanByProfile(UserProfile userProfile, Integer planDays, String planType)
    {
        if (userProfile == null)
        {
            log.error("用户档案为空");
            return null;
        }

        // 构建提示词
        String prompt = deepSeekService.buildStudyPlanPrompt(
            userProfile.getGrade(),
            userProfile.getMajor(),
            userProfile.getSchool(),
            userProfile.getLocation(),
            userProfile.getLearningGoals(),
            userProfile.getDailyStudyHours(),
            userProfile.getStudyIntensity(),
            planDays
        );

        // 调用DeepSeek API生成学习计划
        String aiResponse = deepSeekService.generateStudyPlan(prompt);
        if (StringUtils.isEmpty(aiResponse))
        {
            log.error("AI生成学习计划失败");
            return null;
        }

        try
        {
            // 解析AI响应
            String jsonContent = extractJsonFromResponse(aiResponse);
            JsonNode planNode = objectMapper.readTree(jsonContent);

            // 创建学习计划
            StudyPlan studyPlan = new StudyPlan();
            studyPlan.setUserId(userProfile.getUserId());
            studyPlan.setPlanTitle(planNode.has("planTitle") ? planNode.get("planTitle").asText() : "AI生成学习计划");
            studyPlan.setPlanDescription(planNode.has("planDescription") ? planNode.get("planDescription").asText() : "基于个人信息生成的学习计划");
            studyPlan.setPlanType(planType);
            studyPlan.setStatus("0"); // 未开始
            studyPlan.setPlanContent(jsonContent);
            studyPlan.setTotalHours(planNode.has("totalHours") ? planNode.get("totalHours").asInt() : 0);
            studyPlan.setProgress(0); // 初始进度为0

            // 设置计划起止日期
            Date startDate = DateUtils.getNowDate();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(startDate);
            calendar.add(Calendar.DAY_OF_MONTH, planDays - 1);
            Date endDate = calendar.getTime();
            studyPlan.setStartDate(startDate);
            studyPlan.setEndDate(endDate);

            // 保存学习计划
            studyPlanMapper.insertStudyPlan(studyPlan);

            // 创建每日任务
            createDailyTasks(studyPlan, planNode);

            return studyPlan;
        }
        catch (Exception e)
        {
            log.error("解析AI响应或保存学习计划失败", e);
            return null;
        }
    }

    /**
     * 重新生成学习计划
     * 
     * @param planId 原计划ID
     * @return 新的学习计划
     */
    @Override
    @Transactional
    public StudyPlan regenerateStudyPlan(Long planId)
    {
        // 获取原计划
        StudyPlan oldPlan = studyPlanMapper.selectStudyPlanByPlanId(planId);
        if (oldPlan == null)
        {
            log.error("学习计划不存在，planId: {}", planId);
            return null;
        }

        // 获取用户档案
        UserProfile userProfile = userProfileMapper.selectUserProfileByUserId(oldPlan.getUserId());
        if (userProfile == null)
        {
            log.error("用户档案不存在，userId: {}", oldPlan.getUserId());
            return null;
        }

        // 计算计划天数
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(oldPlan.getStartDate());
        long startTime = calendar.getTimeInMillis();
        calendar.setTime(oldPlan.getEndDate());
        long endTime = calendar.getTimeInMillis();
        int planDays = (int) ((endTime - startTime) / (1000 * 60 * 60 * 24)) + 1;

        // 删除原计划的每日任务
        dailyTaskMapper.deleteDailyTaskByPlanId(planId);
        
        // 删除原计划
        studyPlanMapper.deleteStudyPlanByPlanId(planId);

        // 生成新计划
        return generateStudyPlanByProfile(userProfile, planDays, oldPlan.getPlanType());
    }

    /**
     * 根据反馈调整学习计划
     * 
     * @param planId 计划ID
     * @param feedback 用户反馈
     * @return 调整后的学习计划
     */
    @Override
    @Transactional
    public StudyPlan adjustStudyPlanByFeedback(Long planId, String feedback)
    {
        // 获取原计划
        StudyPlan oldPlan = studyPlanMapper.selectStudyPlanByPlanId(planId);
        if (oldPlan == null)
        {
            log.error("学习计划不存在，planId: {}", planId);
            return null;
        }

        // 获取用户档案
        UserProfile userProfile = userProfileMapper.selectUserProfileByUserId(oldPlan.getUserId());
        if (userProfile == null)
        {
            log.error("用户档案不存在，userId: {}", oldPlan.getUserId());
            return null;
        }

        // 构建调整提示词
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下用户反馈，调整学习计划：\n\n");
        prompt.append("原计划：\n").append(oldPlan.getPlanContent()).append("\n\n");
        prompt.append("用户反馈：\n").append(feedback).append("\n\n");
        prompt.append("请生成调整后的学习计划，保持原有的JSON格式。");

        // 调用DeepSeek API调整学习计划
        String aiResponse = deepSeekService.generateStudyPlan(prompt.toString());
        if (StringUtils.isEmpty(aiResponse))
        {
            log.error("AI调整学习计划失败");
            return null;
        }

        try
        {
            // 解析AI响应
            String jsonContent = extractJsonFromResponse(aiResponse);
            JsonNode planNode = objectMapper.readTree(jsonContent);

            // 更新学习计划
            StudyPlan studyPlan = new StudyPlan();
            studyPlan.setPlanId(planId);
            studyPlan.setPlanTitle(planNode.has("planTitle") ? planNode.get("planTitle").asText() : oldPlan.getPlanTitle());
            studyPlan.setPlanDescription(planNode.has("planDescription") ? planNode.get("planDescription").asText() : oldPlan.getPlanDescription());
            studyPlan.setPlanContent(jsonContent);
            studyPlan.setTotalHours(planNode.has("totalHours") ? planNode.get("totalHours").asInt() : oldPlan.getTotalHours());
            studyPlan.setUpdateTime(DateUtils.getNowDate());

            // 更新学习计划
            studyPlanMapper.updateStudyPlan(studyPlan);

            // 删除原计划的每日任务
            dailyTaskMapper.deleteDailyTaskByPlanId(planId);

            // 创建新的每日任务
            createDailyTasks(studyPlan, planNode);

            return studyPlanMapper.selectStudyPlanByPlanId(planId);
        }
        catch (Exception e)
        {
            log.error("解析AI响应或更新学习计划失败", e);
            return null;
        }
    }

    /**
     * 从AI响应中提取JSON内容
     * 
     * @param aiResponse AI响应
     * @return JSON字符串
     */
    private String extractJsonFromResponse(String aiResponse)
    {
        if (StringUtils.isEmpty(aiResponse))
        {
            return "{}";
        }

        // 查找JSON开始和结束位置
        int startIndex = aiResponse.indexOf("{");
        int endIndex = aiResponse.lastIndexOf("}");

        if (startIndex >= 0 && endIndex >= 0 && endIndex > startIndex)
        {
            return aiResponse.substring(startIndex, endIndex + 1);
        }
        else
        {
            log.error("无法从AI响应中提取JSON内容");
            return "{}";
        }
    }

    /**
     * 创建每日任务
     * 
     * @param studyPlan 学习计划
     * @param planNode JSON节点
     */
    private void createDailyTasks(StudyPlan studyPlan, JsonNode planNode)
    {
        try
        {
            if (!planNode.has("dailyTasks") || !planNode.get("dailyTasks").isArray())
            {
                log.error("学习计划中没有每日任务数据");
                return;
            }

            List<DailyTask> taskList = new ArrayList<>();
            JsonNode dailyTasksNode = planNode.get("dailyTasks");

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(studyPlan.getStartDate());

            for (int i = 0; i < dailyTasksNode.size(); i++)
            {
                JsonNode dayNode = dailyTasksNode.get(i);
                Date taskDate;

                // 使用JSON中的日期或根据开始日期计算
                if (dayNode.has("date") && !StringUtils.isEmpty(dayNode.get("date").asText()))
                {
                    try
                    {
                        taskDate = dateFormat.parse(dayNode.get("date").asText());
                    }
                    catch (Exception e)
                    {
                        calendar.setTime(studyPlan.getStartDate());
                        calendar.add(Calendar.DAY_OF_MONTH, i);
                        taskDate = calendar.getTime();
                    }
                }
                else
                {
                    calendar.setTime(studyPlan.getStartDate());
                    calendar.add(Calendar.DAY_OF_MONTH, i);
                    taskDate = calendar.getTime();
                }

                if (dayNode.has("tasks") && dayNode.get("tasks").isArray())
                {
                    JsonNode tasksNode = dayNode.get("tasks");
                    for (int j = 0; j < tasksNode.size(); j++)
                    {
                        JsonNode taskNode = tasksNode.get(j);
                        DailyTask dailyTask = new DailyTask();
                        dailyTask.setPlanId(studyPlan.getPlanId());
                        dailyTask.setUserId(studyPlan.getUserId());
                        dailyTask.setTaskDate(taskDate);
                        dailyTask.setTaskTitle(taskNode.has("title") ? taskNode.get("title").asText() : "学习任务");
                        dailyTask.setTaskDescription(taskNode.has("description") ? taskNode.get("description").asText() : "");
                        dailyTask.setSubject(taskNode.has("subject") ? taskNode.get("subject").asText() : "");
                        dailyTask.setEstimatedMinutes(taskNode.has("estimatedMinutes") ? taskNode.get("estimatedMinutes").asInt() : 60);
                        dailyTask.setActualMinutes(0); // 初始实际时长为0
                        dailyTask.setStatus("0"); // 未开始
                        dailyTask.setPriority(taskNode.has("priority") ? taskNode.get("priority").asInt() : 2);
                        dailyTask.setTaskContent(taskNode.has("content") ? taskNode.get("content").asText() : "");
                        dailyTask.setCompletionNotes("");
                        taskList.add(dailyTask);
                    }
                }
            }

            if (!taskList.isEmpty())
            {
                // 批量插入每日任务
                for (DailyTask task : taskList)
                {
                    dailyTaskMapper.insertDailyTask(task);
                }
            }
        }
        catch (Exception e)
        {
            log.error("创建每日任务失败", e);
        }
    }
}