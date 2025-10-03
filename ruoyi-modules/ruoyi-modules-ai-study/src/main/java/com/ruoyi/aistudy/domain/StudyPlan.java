package com.ruoyi.aistudy.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 学习计划对象 study_plan
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
public class StudyPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 计划ID */
    private Long planId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 计划标题 */
    @Excel(name = "计划标题")
    private String planTitle;

    /** 计划描述 */
    @Excel(name = "计划描述")
    private String planDescription;

    /** 开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startDate;

    /** 结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date endDate;

    /** 计划状态(0-未开始,1-进行中,2-已完成,3-已暂停) */
    @Excel(name = "计划状态", readConverterExp = "0=未开始,1=进行中,2=已完成,3=已暂停")
    private String status;

    /** AI生成的完整计划内容(JSON格式) */
    @Excel(name = "计划内容")
    private String planContent;

    /** 计划类型(daily-每日计划,weekly-周计划,monthly-月计划) */
    @Excel(name = "计划类型")
    private String planType;

    /** 总学习时长(小时) */
    @Excel(name = "总学习时长")
    private Integer totalHours;

    /** 完成进度(0-100) */
    @Excel(name = "完成进度")
    private Integer progress;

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

    public void setPlanTitle(String planTitle) 
    {
        this.planTitle = planTitle;
    }

    public String getPlanTitle() 
    {
        return planTitle;
    }

    public void setPlanDescription(String planDescription) 
    {
        this.planDescription = planDescription;
    }

    public String getPlanDescription() 
    {
        return planDescription;
    }

    public void setStartDate(Date startDate) 
    {
        this.startDate = startDate;
    }

    public Date getStartDate() 
    {
        return startDate;
    }

    public void setEndDate(Date endDate) 
    {
        this.endDate = endDate;
    }

    public Date getEndDate() 
    {
        return endDate;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setPlanContent(String planContent) 
    {
        this.planContent = planContent;
    }

    public String getPlanContent() 
    {
        return planContent;
    }

    public void setPlanType(String planType) 
    {
        this.planType = planType;
    }

    public String getPlanType() 
    {
        return planType;
    }

    public void setTotalHours(Integer totalHours) 
    {
        this.totalHours = totalHours;
    }

    public Integer getTotalHours() 
    {
        return totalHours;
    }

    public void setProgress(Integer progress) 
    {
        this.progress = progress;
    }

    public Integer getProgress() 
    {
        return progress;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("planId", getPlanId())
            .append("userId", getUserId())
            .append("planTitle", getPlanTitle())
            .append("planDescription", getPlanDescription())
            .append("startDate", getStartDate())
            .append("endDate", getEndDate())
            .append("status", getStatus())
            .append("planContent", getPlanContent())
            .append("planType", getPlanType())
            .append("totalHours", getTotalHours())
            .append("progress", getProgress())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}