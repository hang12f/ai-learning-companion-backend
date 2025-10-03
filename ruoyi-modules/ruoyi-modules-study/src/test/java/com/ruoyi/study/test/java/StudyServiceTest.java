package com.ruoyi.study.test.java;

import com.ruoyi.study.StudyApplication;
import com.ruoyi.study.api.domain.StudySummaryDTO;
import com.ruoyi.study.api.service.IStudyService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest(classes = StudyApplication.class)
@RunWith(SpringRunner.class)
public class StudyServiceTest {
    // 错误写法：注入实现类
    // @Autowired
    // private StudyServiceImpl studyService;

    // 正确写法：注入接口（Spring 会自动匹配其实现类）
    @Autowired
    private IStudyService studyService;

    @Test
    public void testGetDailyStudyInfo() {
        // 先判断 studyService 是否为 null（调试用）
        if (studyService == null) {
            System.out.println("studyService 未注入，为 null！");
            return;
        }

        StudySummaryDTO dto = studyService.getDailyStudyInfo();
        System.out.println("总结：" + dto.getSummaryContent());
        System.out.println("计划：" + dto.getPlanContent());
        assert dto != null;
    }
}