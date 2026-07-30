package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 作业实体类
 * 教师发布的课程作业
 */
@Data
public class Homework {
    private Integer id;                  // 主键ID
    private Integer courseId;            // 课程ID
    private String courseName;           // 课程名称（关联查询）
    private Integer teacherId;           // 教师ID
    private String teacherName;          // 教师姓名（关联查询）
    private String title;                // 作业标题
    private String description;          // 作业要求/描述
    private String attachmentName;       // 附件文件名
    private String attachmentPath;       // 附件存储路径
    private LocalDateTime deadline;      // 截止时间
    private Integer totalScore;          // 总分
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
