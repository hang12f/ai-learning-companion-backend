package com.ruoyi.study.test.java;

import com.ruoyi.study.StudyApplication;
import com.ruoyi.study.api.domain.StudySummaryDTO;
import com.ruoyi.study.service.impl.StudyServiceImpl;
import com.ruoyi.study.strategy.PushContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest(classes = StudyApplication.class)
@RunWith(SpringRunner.class)
public class EmailPushTest {
    @Autowired
    private PushContext pushContext;

    @Autowired
    private StudyServiceImpl studyService;

    @Test
    public void testEmailPush() {
        StudySummaryDTO dto = studyService.getDailyStudyInfo();
        pushContext.push("emailPushStrategy", dto);
        // 查看收件邮箱是否收到邮件，收到则验证成功
    }
}