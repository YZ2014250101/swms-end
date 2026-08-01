-- 为course表添加selectable字段（如果不存在）
-- 先检查字段是否存在，不存在则添加
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'course' AND COLUMN_NAME = 'selectable');
SET @sqlstmt := IF(@exist = 0, 'ALTER TABLE course ADD COLUMN selectable TINYINT DEFAULT 0 COMMENT ''选课开关：1开启 0关闭''', 'SELECT ''Column already exists''');
PREPARE stmt FROM @sqlstmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 创建系统配置表（如果不存在）
CREATE TABLE IF NOT EXISTS system_config (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value VARCHAR(100) NOT NULL COMMENT '配置值',
    config_desc VARCHAR(200) COMMENT '配置描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 初始化选课总开关配置（如果不存在）
INSERT IGNORE INTO system_config (config_key, config_value, config_desc) 
VALUES ('global_selectable', '0', '选课总开关：1开启 0关闭');

-- 创建考试安排表（如果不存在）
CREATE TABLE IF NOT EXISTS exam_schedule (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    course_id INT NOT NULL COMMENT '关联课程ID',
    exam_date VARCHAR(20) NOT NULL COMMENT '考试日期，格式：yyyy-MM-dd',
    exam_time VARCHAR(50) NOT NULL COMMENT '考试时间段，格式：HH:mm-HH:mm',
    classroom VARCHAR(100) NOT NULL COMMENT '考场地点',
    invigilator_id INT NOT NULL COMMENT '监考教师ID',
    remark VARCHAR(500) COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_course_id (course_id),
    INDEX idx_exam_date (exam_date),
    INDEX idx_invigilator_id (invigilator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试安排表';

-- 创建公告分类表（如果不存在）
CREATE TABLE IF NOT EXISTS announcement_category (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序顺序',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1启用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告分类表';

-- 初始化默认公告分类
INSERT IGNORE INTO announcement_category (name, description, sort_order, status) VALUES
('校园通知', '校园范围内的重要通知公告', 1, 1),
('教学通知', '教学相关的通知公告', 2, 1),
('考试信息', '考试相关的信息公告', 3, 1),
('活动通知', '校园活动相关通知', 4, 1),
('其他', '其他类型公告', 5, 1);

-- 创建公告表（如果不存在）
CREATE TABLE IF NOT EXISTS announcement (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    category_id INT NOT NULL COMMENT '分类ID',
    publisher_id INT NOT NULL COMMENT '发布人ID',
    publisher_role VARCHAR(20) NOT NULL COMMENT '发布人角色：admin/teacher',
    course_id INT COMMENT '关联课程ID（课程公告专用）',
    scope TINYINT DEFAULT 0 COMMENT '发布范围：0全校 1学生 2教师 3管理员',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶：0否 1是',
    status TINYINT DEFAULT 0 COMMENT '状态：0待审核 1已发布 2已驳回 3已下架',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    publish_time TIMESTAMP NULL COMMENT '发布时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_publisher (publisher_id, publisher_role),
    INDEX idx_status (status),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 创建排课表（如果不存在）
CREATE TABLE IF NOT EXISTS schedule (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    course_id INT NOT NULL COMMENT '课程ID',
    week_day INT COMMENT '星期几（1-7代表周一至周日）',
    start_section INT COMMENT '开始节次',
    end_section INT COMMENT '结束节次',
    classroom VARCHAR(100) COMMENT '上课教室',
    week_range VARCHAR(100) COMMENT '周次范围（如1-16）',
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排课表';

-- 创建访问日志表（如果不存在）
CREATE TABLE IF NOT EXISTS visit_log (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    visit_date DATE COMMENT '访问日期',
    visit_time DATETIME COMMENT '访问时间',
    url VARCHAR(500) COMMENT '访问URL',
    ip VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '浏览器标识',
    session_id VARCHAR(100) COMMENT '会话ID',
    user_id VARCHAR(50) COMMENT '业务编号',
    username VARCHAR(100) COMMENT '用户名',
    role VARCHAR(20) COMMENT '角色',
    INDEX idx_visit_date (visit_date),
    INDEX idx_url (url(100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问日志表';