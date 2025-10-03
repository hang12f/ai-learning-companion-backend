package com.ruoyi.study.service.impl;

import com.ruoyi.study.api.domain.StudySummaryDTO;
import com.ruoyi.study.api.service.IStudyService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service("studyService")
public class StudyServiceImpl implements IStudyService {
    @Override
    public StudySummaryDTO getDailyStudyInfo() {
        StudySummaryDTO dto = new StudySummaryDTO();
        // 模拟数据（实际可从数据库/文件等获取）
        dto.setSummaryContent("前一天学习了RuoYi-Cloud模块拆分与策略模式");
        dto.setSummaryDate(new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)); // 前一天
        dto.setPlanContent("今天计划实现定时邮件推送学习总结");
        dto.setPlanDate(new Date()); // 当天
        return dto;
    }
}