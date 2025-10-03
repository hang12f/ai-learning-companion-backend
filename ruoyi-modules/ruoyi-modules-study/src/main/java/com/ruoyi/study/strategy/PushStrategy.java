package com.ruoyi.study.strategy;

import com.ruoyi.study.api.domain.StudySummaryDTO;

public interface PushStrategy {
    /** 执行推送 */
    void push(StudySummaryDTO dto);
}