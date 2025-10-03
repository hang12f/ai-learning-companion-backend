-- AI学习计划模块Nacos配置
-- 需要在Nacos控制台中添加以下配置

-- 配置1: ruoyi-ai-study-dev.yml
-- Data ID: ruoyi-ai-study-dev.yml
-- Group: DEFAULT_GROUP
-- 配置格式: YAML
-- 配置内容:
/*
# spring配置
spring:
  redis:
    host: localhost
    port: 6379
    password: 
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/ry-cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true
    username: root
    password: 16923.xzh
  mail:
    host: smtp.qq.com
    username: 2367159408@qq.com
    password: hdkgwlwjgtwpeade
    default-encoding: UTF-8
    port: 465
    properties:
      mail:
        smtp:
          ssl:
            enable: true
          socketFactory:
            class: javax.net.ssl.SSLSocketFactory
            port: 465

# mybatis配置
mybatis:
    # 搜索指定包别名
    typeAliasesPackage: com.ruoyi.aistudy.domain
    # 配置mapper的扫描，找到所有的mapper.xml映射文件
    mapperLocations: classpath:mapper/**/*.xml

# DeepSeek API配置
deepseek:
  api:
    key: sk-b3a307e2d0554386b52d0f6c588e67d9
    url: https://api.deepseek.com/v1/chat/completions
    model: deepseek-chat
    timeout: 30000

# springdoc配置
springdoc:
  gatewayUrl: http://localhost:8081/${spring.application.name}
  api-docs:
    # 是否开启接口文档
    enabled: true
  info:
    # 标题
    title: 'AI学习计划生成接口文档'
    # 描述
    description: 'AI学习计划生成接口描述'
    # 版本
    version: '3.6.6'
    # 作者信息
    contact:
      name: RuoYi
      url: https://ruoyi.vip
*/

-- 配置2: Sentinel限流规则
-- Data ID: sentinel-ruoyi-ai-study
-- Group: DEFAULT_GROUP
-- 配置格式: JSON
-- 配置内容:
/*
[
    {
        "resource": "ruoyi-ai-study",
        "count": 100,
        "grade": 1,
        "limitApp": "default",
        "strategy": 0,
        "controlBehavior": 0
    }
]
*/

-- 需要在Nacos控制台手动添加以上配置
-- 访问地址: http://localhost:8848/nacos
-- 用户名/密码: nacos/nacos

-- 同时需要在网关配置中添加AI学习计划模块的路由
-- 在 ruoyi-gateway-dev.yml 中添加:
/*
        # AI学习计划模块
        - id: ruoyi-ai-study
          uri: lb://ruoyi-ai-study
          predicates:
            - Path=/ai-study/**
          filters:
            - StripPrefix=1
*/