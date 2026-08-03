package com.itheima.swms_web.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 数据库初始化配置类
 * 应用启动时自动执行数据库表结构检查和初始化操作
 */
@Component
public class DatabaseInitConfig {

    // Spring JDBC模板，用于执行SQL语句
    @Resource
    private JdbcTemplate jdbcTemplate;

    /**
     * 应用启动后自动执行的初始化方法
     * 检查并创建必要的数据库表和字段
     */
    @PostConstruct
    public void init() {
        // 为course表添加selectable字段（如果不存在）
        addSelectableColumnIfNotExists();
        
        // 为course表添加考试时间字段（如果不存在）
        addExamTimeColumnsIfNotExists();
        
        // 创建system_config表（如果不存在）
        createSystemConfigTableIfNotExists();
        
        // 初始化选课总开关配置（如果不存在）
        initGlobalSelectableConfig();
        
        // 初始化选课时间段配置（如果不存在）
        initSelectTimeRangeConfig();
        
        // 创建学期表（如果不存在）
        createSemesterTableIfNotExists();
        
        // 创建成绩表（如果不存在）
        createGradeTableIfNotExists();
        
        // 创建考勤表（如果不存在）
        createAttendanceTableIfNotExists();

        // 创建作业表（如果不存在）
        createHomeworkTablesIfNotExists();

        // 创建院系专业班级表
        createDeptMajorClassTables();

        // 创建排课表（如果不存在）
        createScheduleTableIfNotExists();

        // 创建系统日志表
        createSystemLogTable();

        // 创建访问日志表
        createVisitLogTable();

        // 为semester表添加成绩录入开关字段
        addGradeInputEnabledColumnIfNotExists();
    }

    /**
     * 检查并为semester表添加grade_input_enabled字段（成绩录入开关：1开启 0关闭）
     * 管理员可按学期开启/关闭教师成绩录入功能
     */
    private void addGradeInputEnabledColumnIfNotExists() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'semester' AND COLUMN_NAME = 'grade_input_enabled'",
                Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE semester ADD COLUMN grade_input_enabled TINYINT DEFAULT 0 COMMENT '成绩录入开关：1开启 0关闭'");
                System.out.println("已为semester表添加grade_input_enabled字段");
            }
        } catch (Exception e) {
            System.err.println("添加grade_input_enabled字段失败: " + e.getMessage());
        }
    }

    /**
     * 检查并为course表添加selectable字段（选课开关：1开启 0关闭）
     * 如果字段已存在则跳过
     */
    private void addSelectableColumnIfNotExists() {
        try {
            // 检查字段是否存在
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'course' AND COLUMN_NAME = 'selectable'",
                Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE course ADD COLUMN selectable TINYINT DEFAULT 0 COMMENT '选课开关：1开启 0关闭'");
                System.out.println("已为course表添加selectable字段");
            }
        } catch (Exception e) {
            System.err.println("添加selectable字段失败: " + e.getMessage());
        }
    }

    /**
     * 检查并为course表添加考试时间字段
     * 每门课可以单独设置考试开始时间和结束时间
     */
    private void addExamTimeColumnsIfNotExists() {
        try {
            // 检查exam_start_time字段是否存在
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'course' AND COLUMN_NAME = 'exam_start_time'",
                Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE course ADD COLUMN exam_start_time VARCHAR(50) DEFAULT NULL COMMENT '考试开始时间'");
                System.out.println("已为course表添加exam_start_time字段");
            }
            
            // 检查exam_end_time字段是否存在
            count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'course' AND COLUMN_NAME = 'exam_end_time'",
                Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE course ADD COLUMN exam_end_time VARCHAR(50) DEFAULT NULL COMMENT '考试结束时间'");
                System.out.println("已为course表添加exam_end_time字段");
            }
        } catch (Exception e) {
            System.err.println("添加考试时间字段失败: " + e.getMessage());
        }
    }

    /**
     * 创建系统配置表（如果不存在）
     * 用于存储系统级别的配置项，如选课总开关等
     */
    private void createSystemConfigTableIfNotExists() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS system_config (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键'," +
                "config_value VARCHAR(100) NOT NULL COMMENT '配置值'," +
                "config_desc VARCHAR(200) COMMENT '配置描述'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表'");
        } catch (Exception e) {
            System.err.println("创建system_config表失败: " + e.getMessage());
        }
    }

    /**
     * 初始化选课总开关配置
     * 如果配置不存在，则插入默认值（默认关闭状态：0）
     */
    private void initGlobalSelectableConfig() {
        try {
            // 检查配置是否存在
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM system_config WHERE config_key = 'global_selectable'",
                Integer.class
            );
            if (count == null || count == 0) {
                jdbcTemplate.execute("INSERT INTO system_config (config_key, config_value, config_desc) VALUES ('global_selectable', '0', '选课总开关：1开启 0关闭')");
                System.out.println("已初始化选课总开关配置");
            }
        } catch (Exception e) {
            System.err.println("初始化选课总开关配置失败: " + e.getMessage());
        }
    }

    /**
     * 初始化选课时间段配置
     * 如果配置不存在，则插入默认值（空字符串表示未设置时间段）
     */
    private void initSelectTimeRangeConfig() {
        try {
            // 初始化选课开始时间配置
            Integer startCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM system_config WHERE config_key = 'select_start_time'",
                Integer.class
            );
            if (startCount == null || startCount == 0) {
                jdbcTemplate.execute("INSERT INTO system_config (config_key, config_value, config_desc) VALUES ('select_start_time', '', '选课开始时间')");
                System.out.println("已初始化选课开始时间配置");
            }
            
            // 初始化选课结束时间配置
            Integer endCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM system_config WHERE config_key = 'select_end_time'",
                Integer.class
            );
            if (endCount == null || endCount == 0) {
                jdbcTemplate.execute("INSERT INTO system_config (config_key, config_value, config_desc) VALUES ('select_end_time', '', '选课结束时间')");
                System.out.println("已初始化选课结束时间配置");
            }
        } catch (Exception e) {
            System.err.println("初始化选课时间段配置失败: " + e.getMessage());
        }
    }

    /**
     * 创建学期表（如果不存在）
     * 用于存储学年学期信息、选课时间、考试时间、成绩录入时间等配置
     */
    private void createSemesterTableIfNotExists() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS semester (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "academic_year VARCHAR(20) NOT NULL COMMENT '学年，如2025-2026'," +
                "semester_name VARCHAR(20) NOT NULL COMMENT '学期，如第一学期、第二学期'," +
                "start_date VARCHAR(20) COMMENT '学期开始日期'," +
                "end_date VARCHAR(20) COMMENT '学期结束日期'," +
                "select_start_time VARCHAR(30) COMMENT '选课开始时间'," +
                "select_end_time VARCHAR(30) COMMENT '选课结束时间'," +
                "exam_start_time VARCHAR(30) COMMENT '考试开始时间'," +
                "exam_end_time VARCHAR(30) COMMENT '考试结束时间'," +
                "grade_start_time VARCHAR(30) COMMENT '成绩录入开始时间'," +
                "grade_end_time VARCHAR(30) COMMENT '成绩录入结束时间'," +
                "status TINYINT DEFAULT 0 COMMENT '学期状态：0开学 1期中 2期末 3放假'," +
                "is_current TINYINT DEFAULT 0 COMMENT '是否当前学期：0否 1是'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表'");
            System.out.println("学期表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建学期表失败: " + e.getMessage());
        }
    }

    /**
     * 创建成绩表（如果不存在）
     * 用于存储学生的课程成绩信息
     */
    private void createGradeTableIfNotExists() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS grade (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "student_id INT NOT NULL COMMENT '学生ID'," +
                "course_id INT NOT NULL COMMENT '课程ID'," +
                "teacher_id INT NOT NULL COMMENT '授课教师ID'," +
                "daily_score DECIMAL(5,2) DEFAULT NULL COMMENT '平时成绩（0-100）'," +
                "final_score DECIMAL(5,2) DEFAULT NULL COMMENT '期末成绩（0-100）'," +
                "total_score DECIMAL(5,2) DEFAULT NULL COMMENT '综合成绩（平时*30%+期末*70%）'," +
                "status TINYINT DEFAULT 0 COMMENT '状态：0待审核 1已发布 2已驳回'," +
                "reject_reason VARCHAR(500) DEFAULT NULL COMMENT '驳回原因'," +
                "appeal_status TINYINT DEFAULT 0 COMMENT '申诉状态：0无申诉 1申诉中 2申诉通过 3申诉驳回'," +
                "appeal_reason VARCHAR(500) DEFAULT NULL COMMENT '申诉原因'," +
                "appeal_reply VARCHAR(500) DEFAULT NULL COMMENT '申诉回复'," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "UNIQUE KEY uk_student_course (student_id, course_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表'");
            System.out.println("成绩表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建成绩表失败: " + e.getMessage());
        }
    }

    /**
     * 创建考勤表（如果不存在）
     * 用于存储学生的课程考勤记录
     */
    private void createAttendanceTableIfNotExists() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS attendance (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "student_id INT NOT NULL COMMENT '学生ID'," +
                "course_id INT NOT NULL COMMENT '课程ID'," +
                "teacher_id INT NOT NULL COMMENT '授课教师ID'," +
                "attendance_date DATE NOT NULL COMMENT '考勤日期'," +
                "time_section VARCHAR(20) DEFAULT NULL COMMENT '时间段（如：第1-2节）'," +
                "status TINYINT NOT NULL DEFAULT 1 COMMENT '考勤状态：1出勤 2迟到 3早退 4缺勤 5请假'," +
                "remark VARCHAR(500) DEFAULT NULL COMMENT '备注'," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "INDEX idx_student_course_date (student_id, course_id, attendance_date)," +
                "INDEX idx_course_date (course_id, attendance_date)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤表'");
            System.out.println("考勤表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建考勤表失败: " + e.getMessage());
        }
    }

    /**
     * 创建作业表和作业提交表（如果不存在）
     */
    private void createHomeworkTablesIfNotExists() {
        try {
            // 作业表
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS homework (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "course_id INT NOT NULL COMMENT '课程ID'," +
                "teacher_id INT NOT NULL COMMENT '教师ID'," +
                "title VARCHAR(200) NOT NULL COMMENT '作业标题'," +
                "description TEXT COMMENT '作业要求'," +
                "attachment_name VARCHAR(255) DEFAULT NULL COMMENT '附件文件名'," +
                "attachment_path VARCHAR(500) DEFAULT NULL COMMENT '附件路径'," +
                "deadline DATETIME NOT NULL COMMENT '截止时间'," +
                "total_score INT DEFAULT 100 COMMENT '总分'," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "INDEX idx_course (course_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业表'");

            // 作业提交表
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS homework_submission (" +
                "id INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                "homework_id INT NOT NULL COMMENT '作业ID'," +
                "student_id INT NOT NULL COMMENT '学生ID'," +
                "content TEXT COMMENT '提交内容'," +
                "file_name VARCHAR(255) DEFAULT NULL COMMENT '提交文件名'," +
                "file_path VARCHAR(500) DEFAULT NULL COMMENT '文件路径'," +
                "submit_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间'," +
                "score INT DEFAULT NULL COMMENT '得分'," +
                "comment TEXT COMMENT '教师评语'," +
                "status TINYINT DEFAULT 0 COMMENT '状态：0未批改 1已批改'," +
                "grade_time TIMESTAMP NULL DEFAULT NULL COMMENT '批改时间'," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'," +
                "UNIQUE KEY uk_homework_student (homework_id, student_id)," +
                "INDEX idx_homework (homework_id)," +
                "INDEX idx_student (student_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交表'");
            System.out.println("作业表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建作业表失败: " + e.getMessage());
        }
    }

    private void createDeptMajorClassTables() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS department (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "code VARCHAR(50) UNIQUE," +
                "description TEXT," +
                "status TINYINT DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS major (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "code VARCHAR(50) UNIQUE," +
                "department_id INT," +
                "description TEXT," +
                "status TINYINT DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS class_info (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(100) NOT NULL," +
                "code VARCHAR(50) UNIQUE," +
                "major_id INT," +
                "department_id INT," +
                "counselor_id INT," +
                "student_count INT DEFAULT 0," +
                "remark TEXT," +
                "status TINYINT DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            System.out.println("院系专业班级表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建院系表失败: " + e.getMessage());
        }
    }

    private void createSystemLogTable() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS system_log (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "type VARCHAR(20) COMMENT 'login/操作'," +
                "username VARCHAR(100)," +
                "role VARCHAR(20)," +
                "action VARCHAR(200)," +
                "ip VARCHAR(50)," +
                "detail TEXT," +
                "status TINYINT DEFAULT 1," +
                "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            System.out.println("系统日志表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建系统日志表失败: " + e.getMessage());
        }
    }

    private void createScheduleTableIfNotExists() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS schedule (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "course_id INT NOT NULL COMMENT '课程ID'," +
                "week_day INT COMMENT '星期几（1-7）'," +
                "start_section INT COMMENT '开始节次'," +
                "end_section INT COMMENT '结束节次'," +
                "classroom VARCHAR(100) COMMENT '上课教室'," +
                "week_range VARCHAR(100) COMMENT '周次范围（如1-16）'," +
                "INDEX idx_course_id (course_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            System.out.println("排课表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建排课表失败: " + e.getMessage());
        }
    }

    private void createVisitLogTable() {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS visit_log (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "visit_date DATE COMMENT '访问日期'," +
                "visit_time DATETIME COMMENT '访问时间'," +
                "url VARCHAR(500) COMMENT '访问URL'," +
                "ip VARCHAR(50) COMMENT 'IP地址'," +
                "user_agent VARCHAR(500) COMMENT '浏览器标识'," +
                "session_id VARCHAR(100) COMMENT '会话ID'," +
                "user_id VARCHAR(50) COMMENT '业务编号'," +
                "username VARCHAR(100) COMMENT '用户名'," +
                "role VARCHAR(20) COMMENT '角色'," +
                "INDEX idx_visit_date (visit_date)," +
                "INDEX idx_url (url(100))" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            // 已有表补充或修正user_id列（兼容MySQL 5.7）
            try {
                Integer cnt = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'visit_log' AND COLUMN_NAME = 'user_id'",
                    Integer.class);
                if (cnt != null && cnt == 0) {
                    jdbcTemplate.execute("ALTER TABLE visit_log ADD COLUMN user_id VARCHAR(50) COMMENT '业务编号' AFTER session_id");
                    System.out.println("visit_log表已补充user_id列");
                } else if (cnt != null && cnt == 1) {
                    // 列已存在，检查类型是否为VARCHAR，不是则修改
                    String colType = jdbcTemplate.queryForObject(
                        "SELECT DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'visit_log' AND COLUMN_NAME = 'user_id'",
                        String.class);
                    if (colType != null && !"varchar".equalsIgnoreCase(colType)) {
                        jdbcTemplate.execute("ALTER TABLE visit_log MODIFY COLUMN user_id VARCHAR(50) COMMENT '业务编号'");
                        System.out.println("visit_log表user_id列已修改为VARCHAR");
                    }
                }
            } catch (Exception ignored) {}
            System.out.println("访问日志表检查/创建完成");
        } catch (Exception e) {
            System.err.println("创建访问日志表失败: " + e.getMessage());
        }
    }
}