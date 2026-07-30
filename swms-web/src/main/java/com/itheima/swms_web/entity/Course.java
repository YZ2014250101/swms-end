package com.itheima.swms_web.entity;

import lombok.Data;

@Data
public class Course {
    private Integer id;
    private String courseName;
    private String courseNo;
    private Integer teacherId;
    private Integer credit;
    private Integer maxNum;
    private Integer selectedNum;
    private String teacherName;
    private String intro;
    private Integer selectable;
    private String examStartTime;  // 考试开始时间（每门课单独设置）
    private String examEndTime;    // 考试结束时间（每门课单独设置）
    private Integer hours;        // 课程学时（每门课单独设置）
}
