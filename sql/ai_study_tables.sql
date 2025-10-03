-- AI学习计划生成模块数据库表结构

-- ----------------------------
-- 1、用户档案信息表
-- ----------------------------
DROP TABLE IF EXISTS `user_profile`;
CREATE TABLE `user_profile` (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `grade` varchar(50) DEFAULT NULL COMMENT '年级',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `school` varchar(200) DEFAULT NULL COMMENT '学校',
  `location` varchar(200) DEFAULT NULL COMMENT '位置',
  `learning_goals` text COMMENT '学习目标',
  `learning_preferences` text COMMENT '学习偏好',
  `daily_study_hours` int(11) DEFAULT '2' COMMENT '每日学习时长(小时)',
  `study_intensity` int(11) DEFAULT '3' COMMENT '学习强度(1-5)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户档案信息表';

-- ----------------------------
-- 2、学习计划表
-- ----------------------------
DROP TABLE IF EXISTS `study_plan`;
CREATE TABLE `study_plan` (
  `plan_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `plan_title` varchar(200) NOT NULL COMMENT '计划标题',
  `plan_description` text COMMENT '计划描述',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `status` char(1) DEFAULT '0' COMMENT '计划状态(0-未开始,1-进行中,2-已完成,3-已暂停)',
  `plan_content` longtext COMMENT 'AI生成的完整计划内容(JSON格式)',
  `plan_type` varchar(20) DEFAULT 'daily' COMMENT '计划类型(daily-每日计划,weekly-周计划,monthly-月计划)',
  `total_hours` int(11) DEFAULT '0' COMMENT '总学习时长(小时)',
  `progress` int(11) DEFAULT '0' COMMENT '完成进度(0-100)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`plan_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_date` (`start_date`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

-- ----------------------------
-- 3、每日学习任务表
-- ----------------------------
DROP TABLE IF EXISTS `daily_task`;
CREATE TABLE `daily_task` (
  `task_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `plan_id` bigint(20) NOT NULL COMMENT '计划ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `task_date` date NOT NULL COMMENT '任务日期',
  `task_title` varchar(200) NOT NULL COMMENT '任务标题',
  `task_description` text COMMENT '任务描述',
  `subject` varchar(100) DEFAULT NULL COMMENT '学科/科目',
  `estimated_minutes` int(11) DEFAULT '60' COMMENT '预计学习时长(分钟)',
  `actual_minutes` int(11) DEFAULT '0' COMMENT '实际学习时长(分钟)',
  `status` char(1) DEFAULT '0' COMMENT '任务状态(0-未开始,1-进行中,2-已完成,3-已跳过)',
  `priority` int(11) DEFAULT '2' COMMENT '优先级(1-低,2-中,3-高)',
  `task_content` text COMMENT '任务内容详情',
  `completion_notes` text COMMENT '完成备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`task_id`),
  KEY `idx_plan_id` (`plan_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_task_date` (`task_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='每日学习任务表';

-- ----------------------------
-- 插入测试数据
-- ----------------------------

-- 插入测试用户档案
INSERT INTO `user_profile` VALUES 
(1, '大三', '计算机科学与技术', '清华大学', '北京', '提高编程能力，准备考研', '喜欢实践项目，偏好上午学习', 4, 4, NOW(), NOW()),
(2, '大二', '软件工程', '北京大学', '北京', '学好数据结构和算法', '喜欢理论学习，偏好晚上学习', 3, 3, NOW(), NOW());

-- 为新模块添加菜单权限（需要在系统管理中手动配置）
-- 这里提供SQL参考，实际使用时需要根据具体的菜单ID进行调整

-- 主菜单
INSERT INTO sys_menu VALUES('2000', 'AI学习计划', '0', '5', 'ai-study', NULL, '', '1', '0', 'M', '0', '0', '', 'education', 'admin', sysdate(), '', null, 'AI学习计划管理');

-- 用户档案管理
INSERT INTO sys_menu VALUES('2001', '用户档案', '2000', '1', 'profile', 'aistudy/profile/index', '', '1', '0', 'C', '0', '0', 'aistudy:profile:list', 'user', 'admin', sysdate(), '', null, '用户档案菜单');
INSERT INTO sys_menu VALUES('2002', '用户档案查询', '2001', '1', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:profile:query', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2003', '用户档案新增', '2001', '2', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:profile:add', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2004', '用户档案修改', '2001', '3', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:profile:edit', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2005', '用户档案删除', '2001', '4', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:profile:remove', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2006', '用户档案导出', '2001', '5', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:profile:export', '#', 'admin', sysdate(), '', null, '');

-- AI学习计划生成
INSERT INTO sys_menu VALUES('2007', 'AI计划生成', '2000', '2', 'ai-plan', 'aistudy/plan/index', '', '1', '0', 'C', '0', '0', 'aistudy:plan:list', 'guide', 'admin', sysdate(), '', null, 'AI学习计划生成菜单');
INSERT INTO sys_menu VALUES('2008', '计划生成', '2007', '1', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:plan:generate', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2009', '计划重新生成', '2007', '2', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:plan:regenerate', '#', 'admin', sysdate(), '', null, '');
INSERT INTO sys_menu VALUES('2010', '计划调整', '2007', '3', '', '', '', '1', '0', 'F', '0', '0', 'aistudy:plan:adjust', '#', 'admin', sysdate(), '', null, '');