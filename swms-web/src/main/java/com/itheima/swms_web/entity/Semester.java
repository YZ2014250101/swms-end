package com.itheima.swms_web.entity;

import lombok.Data;

/**
 * 学期实体类
 * 存储学年、学期信息以及选课、考试、成绩录入等时间配置
 */
@Data
public class Semester {
    private Integer id;
    private String academicYear;   // 学年，如：2025-2026
    private String semesterName;   // 学期，如：第一学期
    private String startDate;      // 学期开始日期
    private String endDate;        // 学期结束日期
    private String selectStartTime; // 选课开始时间
    private String selectEndTime;   // 选课结束时间
    private String examStartTime;   // 考试开始时间
    private String examEndTime;     // 考试结束时间
    private String gradeStartTime;  // 成绩录入开始时间
    private String gradeEndTime;    // 成绩录入结束时间
    private Integer status;          // 学期状态：0开学 1期中 2期末 3放假
    private String statusName;       // 状态名称（用于页面显示）
    private Integer isCurrent;       // 是否当前学期：0否 1是
    private Integer gradeInputEnabled; // 成绩录入开关：0关闭 1开启
}
