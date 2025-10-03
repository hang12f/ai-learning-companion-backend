package com.ruoyi.aistudy.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 每日学习任务对象 daily_task
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
public class DailyTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 计划ID */
    @Excel(name = "计划ID")
    private Long planId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 任务日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "任务日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date taskDate;

    /** 任务标题 */
    @Excel(name = "任务标题")
    private String taskTitle;

    /** 任务描述 */
    @Excel(name = "任务描述")
    private String taskDescription;

    /** 学科/科目 */
    @Excel(name = "学科")
    private String subject;

    /** 预计学习时长(分钟) */
    @Excel(name = "预计时长")
    private Integer estimatedMinutes;

    /** 实际学习时长(分钟) */
    @Excel(name = "实际时长")
    private Integer actualMinutes;

    /** 任务状态(0-未开始,1-进行中,2-已完成,3-已跳过) */
    @Excel(name = "任务状态", readConverterExp = "0=未开始,1=进行中,2=已完成,3=已跳过")
    private String status;

    /** 优先级(1-低,2-中,3-高) */
    @Excel(name = "优先级", readConverterExp = "1=低,2=中,3=高")
    private Integer priority;

    /** 任务内容详情 */
    @Excel(name = "任务内容")
    private String taskContent;

    /** 完成备注 */
    @Excel(name = "完成备注")
    private String completionNotes;

    public void setTaskId(Long taskId) 
    {
        this.taskId = taskId;
    }

    public Long getTaskId() 
    {
        return taskId;
    }

    public void setPlanId(Long planId) 
    {
        this.planId = planId;
    }

    public Long getPlanId() 
    {
        return planId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setTaskDate(Date taskDate) 
    {
        this.taskDate = taskDate;
    }

    public Date getTaskDate() 
    {
        return taskDate;
    }

    public void setTaskTitle(String taskTitle) 
    {
        this.taskTitle = taskTitle;
    }

    public String getTaskTitle() 
    {
        return taskTitle;
    }

    public void setTaskDescription(String taskDescription) 
    {
        this.taskDescription = taskDescription;
    }

    public String getTaskDescription() 
    {
        return taskDescription;
    }

    public void setSubject(String subject) 
    {
        this.subject = subject;
    }

    public String getSubject() 
    {
        return subject;
    }

    public void setEstimatedMinutes(Integer estimatedMinutes) 
    {
        this.estimatedMinutes = estimatedMinutes;
    }

    public Integer getEstimatedMinutes() 
    {
        return estimatedMinutes;
    }

    public void setActualMinutes(Integer actualMinutes) 
    {
        this.actualMinutes = actualMinutes;
    }

    public Integer getActualMinutes() 
    {
        return actualMinutes;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setPriority(Integer priority) 
    {
        this.priority = priority;
    }

    public Integer getPriority() 
    {
        return priority;
    }

    public void setTaskContent(String taskContent) 
    {
        this.taskContent = taskContent;
    }

    public String getTaskContent() 
    {
        return taskContent;
    }

    public void setCompletionNotes(String completionNotes) 
    {
        this.completionNotes = completionNotes;
    }

    public String getCompletionNotes() 
    {
        return completionNotes;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("taskId", getTaskId())
            .append("planId", getPlanId())
            .append("userId", getUserId())
            .append("taskDate", getTaskDate())
            .append("taskTitle", getTaskTitle())
            .append("taskDescription", getTaskDescription())
            .append("subject", getSubject())
            .append("estimatedMinutes", getEstimatedMinutes())
            .append("actualMinutes", getActualMinutes())
            .append("status", getStatus())
            .append("priority", getPriority())
            .append("taskContent", getTaskContent())
            .append("completionNotes", getCompletionNotes())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}