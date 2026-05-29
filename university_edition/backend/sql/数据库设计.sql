-- 青朗法治平台 - 高校法学院学生版数据库
-- 创建时间: 2024-04-17

-- 创建数据库
CREATE DATABASE IF NOT EXISTS legal_uni DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE legal_uni;

-- 用户表
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码',
  real_name VARCHAR(50) COMMENT '真实姓名',
  email VARCHAR(100) COMMENT '邮箱',
  phone VARCHAR(20) COMMENT '手机号',
  role VARCHAR(20) DEFAULT 'student' COMMENT '角色: student/teacher/admin',
  school VARCHAR(100) COMMENT '学校',
  major VARCHAR(100) COMMENT '专业',
  grade VARCHAR(20) COMMENT '年级',
  avatar VARCHAR(500) COMMENT '头像',
  total_score INT DEFAULT 0 COMMENT '总积分',
  level INT DEFAULT 1 COMMENT '等级',
  status INT DEFAULT 1 COMMENT '状态',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted INT DEFAULT 0 COMMENT '逻辑删除',
  INDEX idx_username (username),
  INDEX idx_school (school)
) COMMENT='用户表';

-- 知识分类表
CREATE TABLE knowledge_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
  parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
  sort INT DEFAULT 0 COMMENT '排序',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) COMMENT='知识分类表';

-- 法律知识表
CREATE TABLE legal_knowledge (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL COMMENT '标题',
  category_id BIGINT COMMENT '分类ID',
  type VARCHAR(50) COMMENT '类型: 法律/法规/司法解释',
  content TEXT COMMENT '内容',
  source VARCHAR(200) COMMENT '来源',
  difficulty INT DEFAULT 1 COMMENT '难度: 1-5',
  tags JSON COMMENT '标签',
  view_count INT DEFAULT 0 COMMENT '浏览次数',
  collect_count INT DEFAULT 0 COMMENT '收藏次数',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_category (category_id),
  INDEX idx_type (type)
) COMMENT='法律知识表';

-- 案例库表
CREATE TABLE legal_case (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  case_name VARCHAR(200) NOT NULL COMMENT '案例名称',
  case_type VARCHAR(50) COMMENT '案例类型',
  court VARCHAR(100) COMMENT '审理法院',
  case_no VARCHAR(50) COMMENT '案号',
  parties TEXT COMMENT '当事人',
  facts TEXT COMMENT '案件事实',
  evidence JSON COMMENT '证据',
  judgment JSON COMMENT '判决结果',
  legal_basis JSON COMMENT '法律依据',
  difficulty INT DEFAULT 1 COMMENT '难度',
  tags JSON COMMENT '标签',
  view_count INT DEFAULT 0,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_case_type (case_type)
) COMMENT='案例库表';

-- 竞赛表
CREATE TABLE competition (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL COMMENT '竞赛标题',
  description TEXT COMMENT '竞赛描述',
  type VARCHAR(20) DEFAULT 'personal' COMMENT '类型: personal/team',
  mode VARCHAR(20) DEFAULT 'practice' COMMENT '模式: timed/challenge/practice',
  start_time TIMESTAMP NOT NULL COMMENT '开始时间',
  end_time TIMESTAMP NOT NULL COMMENT '结束时间',
  duration INT DEFAULT 60 COMMENT '时长(分钟)',
  total_score INT DEFAULT 100 COMMENT '总分',
  passing_score INT DEFAULT 60 COMMENT '及格分',
  question_count INT DEFAULT 50 COMMENT '题目数量',
  status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/running/finished',
  creator_id BIGINT COMMENT '创建人',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_status (status),
  INDEX idx_time (start_time, end_time)
) COMMENT='竞赛表';

-- 题目表
CREATE TABLE question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  type VARCHAR(20) NOT NULL COMMENT '类型: choice/truefalse/analysis',
  category VARCHAR(50) COMMENT '分类',
  content TEXT NOT NULL COMMENT '题目内容',
  options JSON COMMENT '选项(选择题)',
  correct_answer VARCHAR(500) NOT NULL COMMENT '正确答案',
  explanation TEXT COMMENT '解析',
  difficulty INT DEFAULT 1 COMMENT '难度',
  score INT DEFAULT 2 COMMENT '分值',
  tags JSON COMMENT '标签',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_type (type),
  INDEX idx_category (category)
) COMMENT='题目表';

-- 竞赛题目关联表
CREATE TABLE competition_question (
  competition_id BIGINT NOT NULL COMMENT '竞赛ID',
  question_id BIGINT NOT NULL COMMENT '题目ID',
  order_num INT DEFAULT 0 COMMENT '顺序',
  PRIMARY KEY (competition_id, question_id),
  FOREIGN KEY (competition_id) REFERENCES competition(id),
  FOREIGN KEY (question_id) REFERENCES question(id)
) COMMENT='竞赛题目关联表';

-- 参赛记录表
CREATE TABLE competition_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  competition_id BIGINT NOT NULL COMMENT '竞赛ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  start_time TIMESTAMP NULL COMMENT '开始时间',
  end_time TIMESTAMP NULL COMMENT '结束时间',
  answers JSON COMMENT '答案',
  score INT COMMENT '得分',
  rank_num INT COMMENT '排名',
  status VARCHAR(20) DEFAULT 'pending' COMMENT '状态: pending/finished',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_competition (competition_id),
  INDEX idx_user (user_id),
  INDEX idx_status (status),
  FOREIGN KEY (competition_id) REFERENCES competition(id),
  FOREIGN KEY (user_id) REFERENCES sys_user(id)
) COMMENT='参赛记录表';

-- 学习记录表
CREATE TABLE learning_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  content_type VARCHAR(20) COMMENT '内容类型: knowledge/case',
  content_id BIGINT COMMENT '内容ID',
  action VARCHAR(20) COMMENT '动作: view/collect/practice',
  duration INT DEFAULT 0 COMMENT '学习时长(秒)',
  score INT COMMENT '得分',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_content (content_type, content_id),
  FOREIGN KEY (user_id) REFERENCES sys_user(id)
) COMMENT='学习记录表';

-- 错题本表
CREATE TABLE wrong_question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  question_id BIGINT NOT NULL COMMENT '题目ID',
  correct_count INT DEFAULT 0 COMMENT '答对次数',
  wrong_count INT DEFAULT 1 COMMENT '答错次数',
  last_wrong_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '最后答错时间',
  FOREIGN KEY (user_id) REFERENCES sys_user(id),
  FOREIGN KEY (question_id) REFERENCES question(id),
  UNIQUE KEY uk_user_question (user_id, question_id)
) COMMENT='错题本表';

-- 插入初始数据
INSERT INTO sys_user (username, password, real_name, email, role, school, major) VALUES
('admin', '$2a$10$N.zmdr9k7UOCG3bZHWeq.OV9t9ts1IH7lR2TqC8hB7NZF4C8.z7zO', '管理员', 'admin@legal.edu', 'admin', '系统', '系统'),
('student1', '$2a$10$N.zmdr9k7UOCG3bZHWeq.OV9t9ts1IH7lR2TqC8hB7NZF4C8.z7zO', '李明', 'liming@edu.com', 'student', '北京大学法学院', '法学'),
('teacher1', '$2a$10$N.zmdr9k7UOCG3bZHWeq.OV9t9ts1IH7lR2TqC8hB7NZF4C8.z7zO', '王教授', 'wang@edu.com', 'teacher', '清华大学法学院', '法学');

INSERT INTO knowledge_category (category_name, parent_id, sort) VALUES
('刑法', 0, 1),
('民法', 0, 2),
('行政法', 0, 3),
('诉讼法', 0, 4),
('总则', 1, 1),
('分则', 1, 2);
