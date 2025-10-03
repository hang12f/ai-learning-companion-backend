# AI学习计划系统 - RuoYi-Cloud v3.6.6 环境适配指南

## 🎯 系统环境

### 技术栈版本
- **RuoYi-Cloud**: v3.6.6
- **前端**: RuoYi-Vue3
- **Nacos**: 2.4.3
- **MySQL**: 8.0
- **Redis**: 5.0.14.1
- **Sentinel**: 1.8.0
- **Spring Boot**: 2.7.18
- **Spring Cloud**: 2021.0.9
- **Spring Cloud Alibaba**: 2021.0.6.1

### 核心功能
- 🤖 **AI学习计划生成**：基于DeepSeek API智能生成个性化学习计划
- 📧 **定时邮件推送**：每3分钟自动发送学习报告到目标邮箱
- 👤 **用户档案管理**：完整的用户信息管理系统
- 📊 **学习进度跟踪**：实时跟踪学习计划执行情况
- 🎨 **Vue3前端界面**：现代化的前端管理界面

## 🚀 环境部署

### 1. 基础环境准备

#### 必需软件
```bash
# JDK 1.8+
java -version

# MySQL 8.0
mysql --version

# Redis 5.0.14.1
redis-server --version

# Node.js 16+
node --version
npm --version
```

#### 服务端口分配
- **Nacos注册中心**: 8848
- **Sentinel控制台**: 8718
- **网关服务**: 8081
- **认证服务**: 9200
- **系统服务**: 9201
- **AI学习计划模块**: 9209
- **前端服务**: 80

### 2. Nacos 2.4.3 配置

#### 启动Nacos
```bash
# 下载Nacos 2.4.3
# 解压后进入bin目录
startup.cmd -m standalone

# 访问控制台
http://localhost:8848/nacos
# 用户名/密码: nacos/nacos
```

#### 添加配置文件

**配置1: ruoyi-ai-study-dev.yml**
```yaml
# Data ID: ruoyi-ai-study-dev.yml
# Group: DEFAULT_GROUP
# 配置格式: YAML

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
    typeAliasesPackage: com.ruoyi.aistudy.domain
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
    enabled: true
  info:
    title: 'AI学习计划生成接口文档'
    description: 'AI学习计划生成接口描述'
    version: '3.6.6'
    contact:
      name: RuoYi
      url: https://ruoyi.vip
```

**配置2: 网关路由配置**
在 `ruoyi-gateway-dev.yml` 中添加：
```yaml
        # AI学习计划模块
        - id: ruoyi-ai-study
          uri: lb://ruoyi-ai-study
          predicates:
            - Path=/ai-study/**
          filters:
            - StripPrefix=1
```

**配置3: Sentinel限流规则**
```json
# Data ID: sentinel-ruoyi-ai-study
# Group: DEFAULT_GROUP
# 配置格式: JSON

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
```

### 3. MySQL 8.0 数据库配置

#### 创建数据库
```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS `ry-cloud` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE `ry-cloud`;

-- 执行AI学习计划模块表结构
SOURCE sql/ai_study_tables.sql;
```

#### MySQL 8.0 特殊配置
```yaml
# 数据库连接URL (适配MySQL 8.0)
url: jdbc:mysql://localhost:3306/ry-cloud?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true

# 驱动类名
driver-class-name: com.mysql.cj.jdbc.Driver
```

### 4. Redis 5.0.14.1 配置

#### Redis连接配置
```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 10s
    lettuce:
      pool:
        max-active: 200
        max-wait: -1ms
        max-idle: 10
        min-idle: 0
```

### 5. 服务启动顺序

#### 标准启动流程
```bash
# 1. 启动基础服务
# MySQL 8.0 服务
# Redis 5.0.14.1 服务

# 2. 启动Nacos 2.4.3
startup.cmd -m standalone

# 3. 启动Sentinel控制台 (可选)
java -Dserver.port=8718 -Dcsp.sentinel.dashboard.server=localhost:8718 -Dproject.name=sentinel-dashboard -jar sentinel-dashboard-1.8.0.jar

# 4. 启动微服务 (按顺序)
bin\run-gateway.bat          # 网关服务 (8081)
bin\run-auth.bat             # 认证服务 (9200)
bin\run-modules-system.bat   # 系统服务 (9201)
bin\run-modules-ai-study.bat # AI学习计划模块 (9209)

# 5. 启动前端
cd RuoYi-Vue3-master
npm run dev                  # 前端服务 (80)
```

## 🧪 功能测试

### 1. 系统访问测试

#### 基础服务检查
```bash
# 检查Nacos
curl http://localhost:8848/nacos

# 检查网关
curl http://localhost:8081/actuator/health

# 检查AI学习计划模块
curl http://localhost:9209/actuator/health
```

#### 前端访问
- **主页**: http://localhost
- **AI学习计划模块**: http://localhost/#/aistudy/dashboard

### 2. 完整功能测试流程

#### 步骤1: 用户档案管理测试
```
路径: AI学习计划 → 用户档案

操作:
1. 创建测试用户档案
   - 用户ID: 1001
   - 年级: 大三
   - 专业: 计算机科学与技术
   - 学校: 清华大学
   - 位置: 北京
   - 学习目标: 提高编程能力，准备考研
   - 每日学习时长: 4小时
   - 学习强度: 4/5

2. 验证CRUD操作
   - 查询用户档案列表
   - 修改用户档案信息
   - 删除测试数据
```

#### 步骤2: AI学习计划生成测试
```
路径: AI学习计划 → AI计划生成

操作:
1. 选择用户档案 (userId=1001)
2. 配置计划参数:
   - 计划天数: 7天
   - 计划类型: 每日计划
3. 点击"生成AI学习计划"
4. 验证AI响应和计划生成
5. 测试"重新生成"功能
6. 测试"调整计划"功能
```

#### 步骤3: 邮件推送测试
```
路径: AI学习计划 → 邮件推送

操作:
1. 手动发送测试:
   - 用户ID: 1001
   - 目标邮箱: your-email@example.com
   - 点击"发送学习报告"

2. 定时任务测试:
   - 点击"立即执行定时任务"
   - 验证邮件发送记录

3. 验证邮件内容:
   - 检查邮箱收到的HTML格式邮件
   - 确认用户信息、学习计划、每日任务显示正确
```

### 3. API接口测试

#### 使用Postman测试
```bash
# 1. 创建用户档案
POST http://localhost:8081/ai-study/profile
Content-Type: application/json
Authorization: Bearer {token}

{
  "userId": 1002,
  "grade": "大二",
  "major": "软件工程",
  "school": "北京大学",
  "location": "北京",
  "learningGoals": "学好数据结构和算法",
  "learningPreferences": "喜欢理论学习",
  "dailyStudyHours": 3,
  "studyIntensity": 3
}

# 2. 生成学习计划
POST http://localhost:8081/ai-study/ai-study/generate/1002
Content-Type: application/json
Authorization: Bearer {token}

{
  "planDays": 14,
  "planType": "daily"
}

# 3. 发送邮件报告
POST http://localhost:8081/ai-study/email-report/send
Content-Type: application/json
Authorization: Bearer {token}

{
  "userId": 1002,
  "targetEmail": "test@example.com"
}
```

## 📧 邮件功能详解

### 定时任务配置
- **执行频率**: 每3分钟自动执行 (`@Scheduled(fixedRate = 180000)`)
- **执行逻辑**: 
  1. 获取所有用户档案
  2. 查找每个用户的当前学习计划
  3. 获取今日学习任务
  4. 生成HTML格式邮件
  5. 发送到目标邮箱

### 邮件内容特色
- **用户基本信息**: 年级、专业、学校、学习目标
- **学习计划概览**: 计划标题、描述、进度
- **今日学习任务**: 任务列表、优先级、预计时长
- **美观的HTML样式**: 响应式设计、现代化界面
- **任务状态标识**: 不同优先级的颜色标识

### 邮件配置 (QQ邮箱)
```yaml
spring:
  mail:
    host: smtp.qq.com
    username: 2367159408@qq.com
    password: hdkgwlwjgtwpeade  # QQ邮箱授权码
    port: 465
    properties:
      mail:
        smtp:
          ssl:
            enable: true
          socketFactory:
            class: javax.net.ssl.SSLSocketFactory
            port: 465
```

## 🔧 环境适配要点

### 1. RuoYi-Cloud v3.6.6 适配
- ✅ 使用标准的父模块依赖管理
- ✅ 集成RuoYi通用组件 (common-core, common-log, common-security等)
- ✅ 使用标准的启动类注解 (@EnableCustomConfig, @EnableCustomSwagger2等)
- ✅ 遵循RuoYi的权限管理规范 (@RequiresPermissions)

### 2. Nacos 2.4.3 适配
- ✅ 服务注册与发现配置
- ✅ 配置中心集成
- ✅ 命名空间和分组配置
- ✅ 共享配置文件支持

### 3. MySQL 8.0 适配
- ✅ 新版驱动 (mysql-connector-j)
- ✅ 连接参数优化 (allowPublicKeyRetrieval=true)
- ✅ 时区配置 (serverTimezone=GMT%2B8)
- ✅ SSL连接支持

### 4. Redis 5.0.14.1 适配
- ✅ Lettuce连接池配置
- ✅ 连接超时和重试机制
- ✅ 缓存序列化配置
- ✅ 集群模式支持

### 5. Sentinel 1.8.0 适配
- ✅ 流量控制规则配置
- ✅ Nacos数据源持久化
- ✅ 控制台集成
- ✅ 熔断降级配置

## 📱 前端界面

### 主要页面
1. **功能总览** (`/aistudy/dashboard`)
   - 系统状态监控
   - 快速操作面板
   - 一键功能测试
   - 实时统计数据

2. **用户档案管理** (`/aistudy/profile`)
   - 用户信息CRUD操作
   - 档案列表查询
   - 数据导出功能
   - 批量操作支持

3. **AI计划生成** (`/aistudy/plan/generate`)
   - 可视化计划生成
   - 实时AI响应展示
   - 计划调整功能
   - 每日任务时间线

4. **邮件推送管理** (`/aistudy/email`)
   - 手动邮件发送
   - 定时任务控制
   - 发送记录查看
   - 邮件模板预览

5. **系统测试** (`/aistudy/test`)
   - 完整功能测试
   - API接口测试
   - 系统状态检查
   - 测试结果展示

### Vue3 + Element Plus 特色
- 🎨 现代化设计风格
- 📱 响应式布局
- ⚡ 组合式API
- 🔄 实时数据更新
- 🎯 用户友好的交互

## 🛠️ 故障排除

### 常见问题及解决方案

#### 1. 服务启动失败
```bash
# 检查端口占用
netstat -an | findstr "8081\|9209\|8848"

# 检查Nacos连接
curl http://localhost:8848/nacos/v1/ns/operator/metrics

# 查看服务日志
tail -f logs/ruoyi-ai-study/info.log
```

#### 2. 数据库连接问题
```sql
-- 检查MySQL 8.0连接
SHOW VARIABLES LIKE 'version';

-- 检查用户权限
SHOW GRANTS FOR 'root'@'localhost';

-- 检查时区设置
SELECT @@global.time_zone, @@session.time_zone;
```

#### 3. Redis连接问题
```bash
# 检查Redis服务
redis-cli ping

# 检查Redis版本
redis-cli info server

# 测试连接
redis-cli -h localhost -p 6379
```

#### 4. AI API调用问题
- 验证DeepSeek API密钥有效性
- 检查网络连接和防火墙设置
- 查看API调用日志和错误信息

#### 5. 邮件发送问题
- 确认QQ邮箱授权码正确
- 检查SMTP服务器连接
- 验证邮箱安全设置

### 日志查看
```bash
# AI学习计划模块日志
tail -f logs/ruoyi-ai-study/info.log
tail -f logs/ruoyi-ai-study/error.log

# 网关服务日志
tail -f logs/ruoyi-gateway/info.log

# 系统服务日志
tail -f logs/ruoyi-system/info.log
```

## 🎯 性能优化

### 1. 数据库优化
- 连接池配置优化
- 索引设计优化
- 慢查询监控

### 2. 缓存优化
- Redis缓存策略
- 热点数据缓存
- 缓存过期策略

### 3. AI调用优化
- API调用频率控制
- 响应结果缓存
- 异步处理机制

### 4. 邮件优化
- 邮件发送队列
- 批量发送优化
- 失败重试机制

## 🔮 扩展功能

### 已实现功能
- ✅ DeepSeek AI集成
- ✅ 定时邮件推送 (每3分钟)
- ✅ 用户档案管理
- ✅ 学习计划生成和调整
- ✅ Vue3前端界面
- ✅ 完整的测试功能

### 可扩展方向
- 📊 学习数据分析和可视化
- 🤝 多AI模型支持 (ChatGPT, 文心一言等)
- 📱 移动端适配
- 🔔 多种通知方式 (短信、微信等)
- 👥 学习小组和社交功能
- 📈 学习效果评估和建议

## 📞 技术支持

### 环境验证清单
- [ ] Nacos 2.4.3 正常启动并可访问
- [ ] MySQL 8.0 数据库连接正常
- [ ] Redis 5.0.14.1 缓存服务正常
- [ ] 网关服务 (8081) 正常运行
- [ ] AI学习计划模块 (9209) 正常启动
- [ ] 前端界面可正常访问
- [ ] DeepSeek API调用正常
- [ ] 邮件发送功能正常

### 部署验证
1. 访问 http://localhost 确认前端正常
2. 登录系统 (admin/admin123)
3. 进入"AI学习计划"模块
4. 执行完整功能测试
5. 验证邮件推送功能

现在系统已完全适配RuoYi-Cloud v3.6.6环境，所有功能都经过优化和测试！🎉