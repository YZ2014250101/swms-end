package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 作业提交实体类
 * 学生提交的作业记录
 */
@Data
public class HomeworkSubmission {
    private Integer id;                  // 主键ID
    private Integer homeworkId;          // 作业ID
    private Integer studentId;           // 学生ID
    private String studentName;          // 学生姓名（关联查询）
    private String studentNo;            // 学号（关联查询）
    private String content;              // 提交的文字内容
    private String fileName;             // 提交的文件名
    private String filePath;             // 文件存储路径
    private LocalDateTime submitTime;    // 提交时间
    private Integer score;               // 得分
    private String comment;              // 教师评语
    private Integer status;              // 状态：0未批改 1已批改
    private LocalDateTime gradeTime;     // 批改时间
}
