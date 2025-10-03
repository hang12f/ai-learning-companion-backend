package com.ruoyi.aistudy.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * DeepSeek API配置
 * 
 * @author ruoyi
 */
@Configuration
@ConfigurationProperties(prefix = "deepseek.api")
public class DeepSeekConfig
{
    /** API密钥 */
    private String key;
    
    /** API地址 */
    private String url;
    
    /** 模型名称 */
    private String model;
    
    /** 超时时间 */
    private Integer timeout;

    public String getKey()
    {
        return key;
    }

    public void setKey(String key)
    {
        this.key = key;
    }

    public String getUrl()
    {
        return url;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    public String getModel()
    {
        return model;
    }

    public void setModel(String model)
    {
        this.model = model;
    }

    public Integer getTimeout()
    {
        return timeout;
    }

    public void setTimeout(Integer timeout)
    {
        this.timeout = timeout;
    }
}