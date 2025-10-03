package com.ruoyi.aistudy.service;

import com.ruoyi.aistudy.domain.DailyTask;
import com.ruoyi.aistudy.domain.StudyPlan;
import com.ruoyi.aistudy.domain.UserProfile;
import com.ruoyi.aistudy.mapper.DailyTaskMapper;
import com.ruoyi.aistudy.mapper.StudyPlanMapper;
import com.ruoyi.aistudy.mapper.UserProfileMapper;
import com.ruoyi.common.core.utils.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 邮件报告服务
 * 
 * @author ruoyi
 */
@Service
public class EmailReportService
{
    private static final Logger log = LoggerFactory.getLogger(EmailReportService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private StudyPlanMapper studyPlanMapper;

    @Autowired
    private DailyTaskMapper dailyTaskMapper;

    /**
     * 定时发送学习报告邮件 - 每3分钟执行一次
     */
    @Scheduled(fixedRate = 180000) // 3分钟 = 180000毫秒
    public void sendDailyStudyReport()
    {
        log.info("开始执行定时邮件推送任务...");
        
        try
        {
            // 获取所有用户档案
            List<UserProfile> userProfiles = userProfileMapper.selectUserProfileList(new UserProfile());
            
            for (UserProfile userProfile : userProfiles)
            {
                // 获取用户当前的学习计划
                StudyPlan studyPlan = getCurrentStudyPlan(userProfile.getUserId());
                if (studyPlan != null)
                {
                    // 获取今天的学习任务
                    Date today = DateUtils.getNowDate();
                    List<DailyTask> todayTasks = dailyTaskMapper.selectDailyTaskListByUserIdAndDate(
                        userProfile.getUserId(), today);
                    
                    if (!todayTasks.isEmpty())
                    {
                        // 发送邮件报告
                        sendStudyReportEmail(userProfile, studyPlan, todayTasks);
                    }
                }
            }
        }
        catch (Exception e)
        {
            log.error("定时邮件推送任务执行失败", e);
        }
    }

    /**
     * 发送学习报告邮件
     * 
     * @param userProfile 用户档案
     * @param studyPlan 学习计划
     * @param dailyTasks 每日任务
     */
    public void sendStudyReportEmail(UserProfile userProfile, StudyPlan studyPlan, List<DailyTask> dailyTasks)
    {
        try
        {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // 设置邮件基本信息
            helper.setFrom("2367159408@qq.com");
            helper.setTo("target@example.com"); // 这里可以设置为用户的邮箱或固定的目标邮箱
            helper.setSubject("📚 每日学习计划报告 - " + new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
            
            // 生成邮件内容
            String emailContent = generateEmailContent(userProfile, studyPlan, dailyTasks);
            helper.setText(emailContent, true);
            
            // 发送邮件
            mailSender.send(message);
            log.info("成功发送学习报告邮件给用户: {}", userProfile.getUserId());
        }
        catch (Exception e)
        {
            log.error("发送学习报告邮件失败，用户ID: {}", userProfile.getUserId(), e);
        }
    }

    /**
     * 手动发送学习报告邮件
     * 
     * @param userId 用户ID
     * @param targetEmail 目标邮箱
     * @return 发送结果
     */
    public boolean sendStudyReportManually(Long userId, String targetEmail)
    {
        try
        {
            UserProfile userProfile = userProfileMapper.selectUserProfileByUserId(userId);
            if (userProfile == null)
            {
                log.error("用户档案不存在，用户ID: {}", userId);
                return false;
            }

            StudyPlan studyPlan = getCurrentStudyPlan(userId);
            if (studyPlan == null)
            {
                log.error("用户没有有效的学习计划，用户ID: {}", userId);
                return false;
            }

            Date today = DateUtils.getNowDate();
            List<DailyTask> todayTasks = dailyTaskMapper.selectDailyTaskListByUserIdAndDate(userId, today);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom("2367159408@qq.com");
            helper.setTo(targetEmail);
            helper.setSubject("📚 学习计划报告 - " + new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
            
            String emailContent = generateEmailContent(userProfile, studyPlan, todayTasks);
            helper.setText(emailContent, true);
            
            mailSender.send(message);
            log.info("手动发送学习报告邮件成功，用户ID: {}, 目标邮箱: {}", userId, targetEmail);
            return true;
        }
        catch (Exception e)
        {
            log.error("手动发送学习报告邮件失败，用户ID: {}, 目标邮箱: {}", userId, targetEmail, e);
            return false;
        }
    }

    /**
     * 生成邮件内容
     * 
     * @param userProfile 用户档案
     * @param studyPlan 学习计划
     * @param dailyTasks 每日任务
     * @return 邮件HTML内容
     */
    private String generateEmailContent(UserProfile userProfile, StudyPlan studyPlan, List<DailyTask> dailyTasks)
    {
        StringBuilder content = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy年MM月dd日");
        String today = dateFormat.format(new Date());
        
        content.append("<!DOCTYPE html>");
        content.append("<html><head><meta charset='UTF-8'>");
        content.append("<style>");
        content.append("body { font-family: 'Microsoft YaHei', Arial, sans-serif; line-height: 1.6; color: #333; }");
        content.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        content.append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 10px 10px 0 0; text-align: center; }");
        content.append(".content { background: #f8f9fa; padding: 20px; border-radius: 0 0 10px 10px; }");
        content.append(".user-info { background: white; padding: 15px; border-radius: 8px; margin-bottom: 20px; border-left: 4px solid #667eea; }");
        content.append(".plan-info { background: white; padding: 15px; border-radius: 8px; margin-bottom: 20px; border-left: 4px solid #28a745; }");
        content.append(".task-item { background: white; padding: 12px; margin: 10px 0; border-radius: 6px; border-left: 3px solid #ffc107; }");
        content.append(".task-title { font-weight: bold; color: #495057; margin-bottom: 5px; }");
        content.append(".task-meta { font-size: 12px; color: #6c757d; }");
        content.append(".priority-high { border-left-color: #dc3545 !important; }");
        content.append(".priority-medium { border-left-color: #ffc107 !important; }");
        content.append(".priority-low { border-left-color: #28a745 !important; }");
        content.append(".footer { text-align: center; margin-top: 20px; color: #6c757d; font-size: 12px; }");
        content.append("</style></head><body>");
        
        content.append("<div class='container'>");
        
        // 邮件头部
        content.append("<div class='header'>");
        content.append("<h1>📚 AI学习计划报告</h1>");
        content.append("<p>").append(today).append("</p>");
        content.append("</div>");
        
        content.append("<div class='content'>");
        
        // 用户信息
        content.append("<div class='user-info'>");
        content.append("<h3>👤 学员信息</h3>");
        content.append("<p><strong>年级：</strong>").append(userProfile.getGrade() != null ? userProfile.getGrade() : "未设置").append("</p>");
        content.append("<p><strong>专业：</strong>").append(userProfile.getMajor() != null ? userProfile.getMajor() : "未设置").append("</p>");
        content.append("<p><strong>学校：</strong>").append(userProfile.getSchool() != null ? userProfile.getSchool() : "未设置").append("</p>");
        content.append("<p><strong>学习目标：</strong>").append(userProfile.getLearningGoals() != null ? userProfile.getLearningGoals() : "未设置").append("</p>");
        content.append("</div>");
        
        // 学习计划信息
        content.append("<div class='plan-info'>");
        content.append("<h3>📋 当前学习计划</h3>");
        content.append("<p><strong>计划标题：</strong>").append(studyPlan.getPlanTitle()).append("</p>");
        content.append("<p><strong>计划描述：</strong>").append(studyPlan.getPlanDescription() != null ? studyPlan.getPlanDescription() : "无").append("</p>");
        content.append("<p><strong>计划进度：</strong>").append(studyPlan.getProgress()).append("%</p>");
        content.append("</div>");
        
        // 今日学习任务
        content.append("<h3>📝 今日学习任务</h3>");
        if (dailyTasks.isEmpty())
        {
            content.append("<p style='text-align: center; color: #6c757d;'>今日暂无学习任务</p>");
        }
        else
        {
            for (DailyTask task : dailyTasks)
            {
                String priorityClass = "";
                String priorityText = "";
                switch (task.getPriority())
                {
                    case 3:
                        priorityClass = "priority-high";
                        priorityText = "高优先级";
                        break;
                    case 2:
                        priorityClass = "priority-medium";
                        priorityText = "中优先级";
                        break;
                    case 1:
                        priorityClass = "priority-low";
                        priorityText = "低优先级";
                        break;
                    default:
                        priorityClass = "priority-medium";
                        priorityText = "中优先级";
                        break;
                }
                
                String statusText = "";
                switch (task.getStatus())
                {
                    case "0":
                        statusText = "未开始";
                        break;
                    case "1":
                        statusText = "进行中";
                        break;
                    case "2":
                        statusText = "已完成";
                        break;
                    case "3":
                        statusText = "已跳过";
                        break;
                    default:
                        statusText = "未知状态";
                        break;
                }
                
                content.append("<div class='task-item ").append(priorityClass).append("'>");
                content.append("<div class='task-title'>").append(task.getTaskTitle()).append("</div>");
                if (task.getSubject() != null && !task.getSubject().isEmpty())
                {
                    content.append("<p><strong>科目：</strong>").append(task.getSubject()).append("</p>");
                }
                if (task.getTaskDescription() != null && !task.getTaskDescription().isEmpty())
                {
                    content.append("<p><strong>描述：</strong>").append(task.getTaskDescription()).append("</p>");
                }
                content.append("<div class='task-meta'>");
                content.append("预计时长：").append(task.getEstimatedMinutes()).append("分钟 | ");
                content.append("优先级：").append(priorityText).append(" | ");
                content.append("状态：").append(statusText);
                content.append("</div>");
                content.append("</div>");
            }
        }
        
        content.append("</div>");
        
        // 邮件尾部
        content.append("<div class='footer'>");
        content.append("<p>🤖 此邮件由AI学习计划系统自动发送</p>");
        content.append("<p>如有问题，请联系系统管理员</p>");
        content.append("</div>");
        
        content.append("</div>");
        content.append("</body></html>");
        
        return content.toString();
    }

    /**
     * 获取用户当前的学习计划
     * 
     * @param userId 用户ID
     * @return 学习计划
     */
    private StudyPlan getCurrentStudyPlan(Long userId)
    {
        List<StudyPlan> plans = studyPlanMapper.selectStudyPlanListByUserId(userId);
        if (plans != null && !plans.isEmpty())
        {
            // 返回最新的学习计划
            return plans.get(0);
        }
        return null;
    }
}