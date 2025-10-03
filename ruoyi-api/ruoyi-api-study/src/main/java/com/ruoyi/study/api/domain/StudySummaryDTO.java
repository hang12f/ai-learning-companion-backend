package com.ruoyi.study.api.domain;

import java.io.Serializable;
import java.util.Date;

public class StudySummaryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String summaryContent; // 前一天学习总结
    private Date summaryDate;      // 总结日期（前一天）
    private String planContent;    // 当天学习计划
    private Date planDate;         // 计划日期（当天）

    // getter + setter
    public String getSummaryContent() { return summaryContent; }
    public void setSummaryContent(String summaryContent) { this.summaryContent = summaryContent; }
    public Date getSummaryDate() { return summaryDate; }
    public void setSummaryDate(Date summaryDate) { this.summaryDate = summaryDate; }
    public String getPlanContent() { return planContent; }
    public void setPlanContent(String planContent) { this.planContent = planContent; }
    public Date getPlanDate() { return planDate; }
    public void setPlanDate(Date planDate) { this.planDate = planDate; }
}