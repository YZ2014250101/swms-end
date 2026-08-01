package com.itheima.swms_web.entity;

import lombok.Data;

/**
 * 排课实体类
 * 存储课程的排课信息，包括上课时间、地点等
 */
@Data
public class Schedule {
    private Integer id;
    private Integer courseId;      // 课程ID
    private Integer weekDay;       // 星期几（1-7代表周一至周日）
    private Integer startSection;  // 开始节次
    private Integer endSection;    // 结束节次
    private String classroom;      // 上课教室
    private String weekRange;      // 周次范围（如"1-16"或"1-16周"）
    
    // 关联查询字段
    private String courseName;     // 课程名称
    private String teacherName;    // 授课教师姓名
    private String courseNo;       // 课程编号
}
