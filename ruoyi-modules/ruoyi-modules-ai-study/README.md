# AI学习计划生成模块

## 模块简介

AI学习计划生成模块是基于RuoYi微服务架构开发的智能学习计划生成系统。该模块集成了DeepSeek AI API，能够根据用户的个人信息（年级、专业、学校、位置等）自动生成个性化的详细学习计划，精确到每日的学习任务安排。

## 主要功能

### 1. 用户档案管理
- 用户基本信息录入（年级、专业、学校、位置）
- 学习目标和偏好设置
- 每日学习时长和学习强度配置

### 2. AI学习计划生成
- 基于用户档案信息生成个性化学习计划
- 支持不同时长的计划生成（7天、14天、30天等）
- 精确到每日的学习任务分解
- 包含学科分配、时间安排、学习内容等详细信息

### 3. 学习计划管理
- 学习计划的查看、编辑、删除
- 计划执行进度跟踪
- 学习任务状态管理

### 4. 智能调整功能
- 根据用户反馈调整学习计划
- 重新生成学习计划
- 计划优化建议

## 技术架构

### 后端技术栈
- **框架**: Spring Boot 2.5.15 + Spring Cloud
- **数据库**: MySQL 8.0
- **ORM**: MyBatis
- **AI集成**: DeepSeek API
- **服务注册**: Nacos
- **API文档**: SpringDoc (Swagger 3)

### 数据库设计
- `user_profile`: 用户档案信息表
- `study_plan`: 学习计划表
- `daily_task`: 每日学习任务表

## 部署说明

### 1. 环境要求
- JDK 8+
- MySQL 8.0+
- Nacos 2.0+
- Redis 6.0+

### 2. 数据库初始化
```sql
-- 执行数据库初始化脚本
source sql/ai_study_tables.sql
```

### 3. 配置文件
在 `application.yml` 中配置：
```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ry-cloud
    username: root
    password: 16923.xzh

# DeepSeek API配置
deepseek:
  api:
    key: sk-b3a307e2d0554386b52d0f6c588e67d9
    url: https://api.deepseek.com/v1/chat/completions
    model: deepseek-chat
```

### 4. 启动服务
```bash
# 启动Nacos
# 启动网关服务
bin/run-gateway.bat

# 启动AI学习计划模块
bin/run-modules-ai-study.bat
```

### 5. 网关路由配置
在Nacos配置中心的 `ruoyi-gateway-dev.yml` 中添加：
```yaml
spring:
  cloud:
    gateway:
      routes:
        # AI学习计划模块
        - id: ruoyi-ai-study
          uri: lb://ruoyi-ai-study
          predicates:
            - Path=/ai-study/**
          filters:
            - StripPrefix=1
```

## API接口文档

### 1. 用户档案管理
- `GET /profile/list` - 查询用户档案列表
- `GET /profile/{userId}` - 获取用户档案详情
- `POST /profile` - 新增用户档案
- `PUT /profile` - 修改用户档案
- `DELETE /profile/{userIds}` - 删除用户档案

### 2. AI学习计划生成
- `POST /ai-study/generate/{userId}` - 为用户生成AI学习计划
- `POST /ai-study/regenerate/{planId}` - 重新生成学习计划
- `POST /ai-study/adjust/{planId}` - 根据反馈调整学习计划

### 3. 请求示例

#### 生成学习计划
```json
POST /ai-study/generate/1
{
  "planDays": 14,
  "planType": "daily"
}
```

#### 调整学习计划
```json
POST /ai-study/adjust/1
{
  "feedback": "希望增加更多的编程实践时间，减少理论学习时间"
}
```

## 使用流程

1. **创建用户档案**
   - 填写基本信息（年级、专业、学校、位置）
   - 设置学习目标和偏好
   - 配置每日学习时长和强度

2. **生成学习计划**
   - 选择计划天数和类型
   - 系统调用DeepSeek AI生成个性化计划
   - 自动创建每日学习任务

3. **执行和跟踪**
   - 查看每日学习任务
   - 更新任务完成状态
   - 记录学习时长和备注

4. **优化调整**
   - 根据学习效果提供反馈
   - 系统智能调整学习计划
   - 重新生成优化后的计划

## 注意事项

1. **API密钥安全**
   - DeepSeek API密钥请妥善保管
   - 生产环境建议使用环境变量配置

2. **数据库连接**
   - 确保数据库连接信息正确
   - 建议使用连接池优化性能

3. **服务依赖**
   - 确保Nacos服务正常运行
   - 网关服务需要先于业务模块启动

4. **AI调用限制**
   - 注意DeepSeek API的调用频率限制
   - 建议添加缓存机制优化性能

## 扩展功能

- 学习进度统计分析
- 学习效果评估
- 多种AI模型支持
- 学习计划模板库
- 社交学习功能

## 技术支持

如有问题，请联系开发团队或查看相关文档。