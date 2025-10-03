import com.ruoyi.study.api.domain.StudySummaryDTO;
import org.junit.Test;

import java.util.Date;

public class StudySummaryDTOTest {
   @Test
    public void testDTO() {
        StudySummaryDTO dto = new StudySummaryDTO();
        dto.setSummaryContent("测试总结");
        dto.setSummaryDate(new Date());
        System.out.println(dto.getSummaryContent()); // 应输出“测试总结”
    }


}