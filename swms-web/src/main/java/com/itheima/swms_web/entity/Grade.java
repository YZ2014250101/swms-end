package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 成绩实体类
 * 存储学生的课程成绩信息，包括平时成绩、期末成绩、综合成绩等
 */
@Data
public class Grade {
    private Integer id;               // 主键ID
    private Integer studentId;        // 学生ID
    private String studentName;       // 学生姓名（关联查询字段）
    private String studentNo;         // 学号（关联查询字段）
    private Integer courseId;         // 课程ID
    private String courseName;        // 课程名称（关联查询字段）
    private String courseNo;          // 课程编号（关联查询字段）
    private Integer teacherId;        // 授课教师ID
    private String teacherName;       // 教师姓名（关联查询字段）
    private Double dailyScore;        // 平时成绩（0-100）
    private Double finalScore;        // 期末成绩（0-100）
    private Double totalScore;        // 综合成绩（自动核算：平时*30% + 期末*70%）
    private Integer status;           // 状态：0待审核 1已发布 2已驳回
    private String rejectReason;      // 驳回原因
    private Integer appealStatus;     // 申诉状态：0无申诉 1申诉中 2申诉通过 3申诉驳回
    private String appealReason;      // 申诉原因
    private String appealReply;       // 申诉回复
    private LocalDateTime createTime;  // 创建时间
    private LocalDateTime updateTime;  // 更新时间
}
