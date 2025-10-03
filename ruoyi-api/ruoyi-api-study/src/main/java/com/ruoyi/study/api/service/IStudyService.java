package com.ruoyi.study.api.service;

import com.ruoyi.study.api.domain.StudySummaryDTO;

public interface IStudyService {
    /** 获取每日学习总结和计划 */
    StudySummaryDTO getDailyStudyInfo();
}