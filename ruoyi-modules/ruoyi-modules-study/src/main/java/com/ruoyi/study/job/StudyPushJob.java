package com.ruoyi.study.job;

import com.ruoyi.study.api.domain.StudySummaryDTO;
import com.ruoyi.study.api.service.IStudyService;
import com.ruoyi.study.strategy.PushContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class StudyPushJob {
    @Autowired
    private IStudyService studyService;

    @Autowired
    private PushContext pushContext;

    /**
     * 定时任务：每天早上7点执行
     * cron表达式：秒 分 时 日 月 周 年（年可选）
     * 0 0 7 * * ? 表示每天7:00:00执行
     */
//    @Scheduled(cron = "0 0 7 * * ?")
    @Scheduled(cron = "0 0/3 * * * ?")

    public void pushDailyStudyInfo() {
        StudySummaryDTO dto = studyService.getDailyStudyInfo();
        pushContext.push("emailPushStrategy", dto);
        System.out.println("定时任务执行：已推送学习总结与计划");
    }

    /**
     * 测试用：每1分钟执行一次（调试时用，正式环境注释）
     */
    // @Scheduled(cron = "0 0/1 * * * ?")
    // public void testPush() {
    //     pushDailyStudyInfo();
    // }
}