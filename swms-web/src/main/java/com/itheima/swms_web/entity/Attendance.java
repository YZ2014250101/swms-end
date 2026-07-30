package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤实体类
 * 存储学生的课程考勤信息，包括出勤、迟到、早退、缺勤等状态
 */
@Data
public class Attendance {
    private Integer id;                // 主键ID
    private Integer studentId;         // 学生ID
    private String studentName;       // 学生姓名（关联查询字段）
    private String studentNo;          // 学号（关联查询字段）
    private Integer courseId;          // 课程ID
    private String courseName;         // 课程名称（关联查询字段）
    private String courseNo;           // 课程编号（关联查询字段）
    private Integer teacherId;         // 授课教师ID
    private String teacherName;        // 教师姓名（关联查询字段）
    private LocalDate attendanceDate;  // 考勤日期
    private String timeSection;        // 时间段（如: 第1-2节）
    private Integer status;            // 考勤状态：1出勤 2迟到 3早退 4缺勤 5请假
    private String remark;             // 备注
    private LocalDateTime createTime;  // 创建时间
    private LocalDateTime updateTime;  // 更新时间
}
