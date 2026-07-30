package com.itheima.swms_web.entity;

import lombok.Data;

/**
 * 考试安排实体类
 * 存储期末考试的考场安排信息，包括课程、时间、地点、监考教师等
 */
@Data
public class ExamSchedule {
    private Integer id;
    private Integer courseId;           // 关联课程ID
    private String courseName;          // 课程名称（关联查询字段）
    private String courseNo;            // 课程编号（关联查询字段）
    private String examDate;            // 考试日期，格式：yyyy-MM-dd
    private String examTime;            // 考试时间段，格式：HH:mm-HH:mm
    private String classroom;           // 考场地点
    private Integer invigilatorId;      // 监考教师ID
    private String invigilatorName;     // 监考教师姓名（关联查询字段）
    private String remark;              // 备注
}
