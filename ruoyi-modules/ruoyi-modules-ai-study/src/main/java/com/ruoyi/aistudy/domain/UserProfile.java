package com.ruoyi.aistudy.domain;

import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户档案信息对象 user_profile
 * 
 * @author ruoyi
 * @date 2024-01-01
 */
public class UserProfile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 年级 */
    @Excel(name = "年级")
    private String grade;

    /** 专业 */
    @Excel(name = "专业")
    private String major;

    /** 学校 */
    @Excel(name = "学校")
    private String school;

    /** 位置 */
    @Excel(name = "位置")
    private String location;

    /** 学习目标 */
    @Excel(name = "学习目标")
    private String learningGoals;

    /** 学习偏好 */
    @Excel(name = "学习偏好")
    private String learningPreferences;

    /** 每日学习时长(小时) */
    @Excel(name = "每日学习时长")
    private Integer dailyStudyHours;

    /** 学习强度(1-5) */
    @Excel(name = "学习强度")
    private Integer studyIntensity;

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setGrade(String grade) 
    {
        this.grade = grade;
    }

    public String getGrade() 
    {
        return grade;
    }

    public void setMajor(String major) 
    {
        this.major = major;
    }

    public String getMajor() 
    {
        return major;
    }

    public void setSchool(String school) 
    {
        this.school = school;
    }

    public String getSchool() 
    {
        return school;
    }

    public void setLocation(String location) 
    {
        this.location = location;
    }

    public String getLocation() 
    {
        return location;
    }

    public void setLearningGoals(String learningGoals) 
    {
        this.learningGoals = learningGoals;
    }

    public String getLearningGoals() 
    {
        return learningGoals;
    }

    public void setLearningPreferences(String learningPreferences) 
    {
        this.learningPreferences = learningPreferences;
    }

    public String getLearningPreferences() 
    {
        return learningPreferences;
    }

    public void setDailyStudyHours(Integer dailyStudyHours) 
    {
        this.dailyStudyHours = dailyStudyHours;
    }

    public Integer getDailyStudyHours() 
    {
        return dailyStudyHours;
    }

    public void setStudyIntensity(Integer studyIntensity) 
    {
        this.studyIntensity = studyIntensity;
    }

    public Integer getStudyIntensity() 
    {
        return studyIntensity;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("userId", getUserId())
            .append("grade", getGrade())
            .append("major", getMajor())
            .append("school", getSchool())
            .append("location", getLocation())
            .append("learningGoals", getLearningGoals())
            .append("learningPreferences", getLearningPreferences())
            .append("dailyStudyHours", getDailyStudyHours())
            .append("studyIntensity", getStudyIntensity())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}