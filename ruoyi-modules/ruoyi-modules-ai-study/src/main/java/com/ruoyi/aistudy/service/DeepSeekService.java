package com.ruoyi.aistudy.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.aistudy.config.DeepSeekConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

/**
 * DeepSeek API服务
 * 
 * @author ruoyi
 */
@Service
public class DeepSeekService
{
    private static final Logger log = LoggerFactory.getLogger(DeepSeekService.class);

    @Autowired
    private DeepSeekConfig deepSeekConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用DeepSeek API生成学习计划
     * 
     * @param prompt 提示词
     * @return AI生成的内容
     */
    public String generateStudyPlan(String prompt)
    {
        try (CloseableHttpClient httpClient = HttpClients.createDefault())
        {
            HttpPost httpPost = new HttpPost(deepSeekConfig.getUrl());
            
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + deepSeekConfig.getKey());
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepSeekConfig.getModel());
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            messages.add(message);
            
            requestBody.put("messages", messages);
            requestBody.put("max_tokens", 4000);
            requestBody.put("temperature", 0.7);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            httpPost.setEntity(new StringEntity(jsonBody, "UTF-8"));
            
            log.info("发送DeepSeek API请求: {}", jsonBody);
            
            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost))
            {
                String responseBody = EntityUtils.toString(response.getEntity(), "UTF-8");
                log.info("DeepSeek API响应: {}", responseBody);
                
                if (response.getStatusLine().getStatusCode() == 200)
                {
                    // 解析响应
                    JsonNode jsonNode = objectMapper.readTree(responseBody);
                    JsonNode choices = jsonNode.get("choices");
                    if (choices != null && choices.isArray() && choices.size() > 0)
                    {
                        JsonNode firstChoice = choices.get(0);
                        JsonNode messageNode = firstChoice.get("message");
                        if (messageNode != null)
                        {
                            JsonNode content = messageNode.get("content");
                            if (content != null)
                            {
                                return content.asText();
                            }
                        }
                    }
                }
                else
                {
                    log.error("DeepSeek API调用失败，状态码: {}, 响应: {}", 
                             response.getStatusLine().getStatusCode(), responseBody);
                }
            }
        }
        catch (IOException e)
        {
            log.error("调用DeepSeek API异常", e);
        }
        catch (Exception e)
        {
            log.error("处理DeepSeek API响应异常", e);
        }
        
        return null;
    }

    /**
     * 构建学习计划生成的提示词
     * 
     * @param grade 年级
     * @param major 专业
     * @param school 学校
     * @param location 位置
     * @param learningGoals 学习目标
     * @param dailyStudyHours 每日学习时长
     * @param studyIntensity 学习强度
     * @param planDays 计划天数
     * @return 提示词
     */
    public String buildStudyPlanPrompt(String grade, String major, String school, String location, 
                                      String learningGoals, Integer dailyStudyHours, Integer studyIntensity, Integer planDays)
    {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为以下学生制定一份详细的学习计划：\n\n");
        prompt.append("学生信息：\n");
        prompt.append("- 年级：").append(grade).append("\n");
        prompt.append("- 专业：").append(major).append("\n");
        prompt.append("- 学校：").append(school).append("\n");
        prompt.append("- 位置：").append(location).append("\n");
        prompt.append("- 学习目标：").append(learningGoals).append("\n");
        prompt.append("- 每日学习时长：").append(dailyStudyHours).append("小时\n");
        prompt.append("- 学习强度：").append(studyIntensity).append("/5\n");
        prompt.append("- 计划天数：").append(planDays).append("天\n\n");
        
        prompt.append("请生成一份详细的学习计划，要求：\n");
        prompt.append("1. 精确到每一天的学习安排\n");
        prompt.append("2. 包含具体的学习科目、时间分配和学习内容\n");
        prompt.append("3. 考虑学习强度和每日时长限制\n");
        prompt.append("4. 结合专业特点和学习目标\n");
        prompt.append("5. 安排适当的复习和休息时间\n");
        prompt.append("6. 返回JSON格式，包含每日详细任务\n\n");
        
        prompt.append("JSON格式示例：\n");
        prompt.append("{\n");
        prompt.append("  \"planTitle\": \"计划标题\",\n");
        prompt.append("  \"planDescription\": \"计划描述\",\n");
        prompt.append("  \"totalHours\": 总学习时长,\n");
        prompt.append("  \"dailyTasks\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"day\": 1,\n");
        prompt.append("      \"date\": \"2024-01-01\",\n");
        prompt.append("      \"tasks\": [\n");
        prompt.append("        {\n");
        prompt.append("          \"subject\": \"科目名称\",\n");
        prompt.append("          \"title\": \"任务标题\",\n");
        prompt.append("          \"description\": \"任务描述\",\n");
        prompt.append("          \"estimatedMinutes\": 预计时长分钟,\n");
        prompt.append("          \"priority\": 优先级1-3,\n");
        prompt.append("          \"content\": \"具体学习内容\"\n");
        prompt.append("        }\n");
        prompt.append("      ]\n");
        prompt.append("    }\n");
        prompt.append("  ]\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }
}