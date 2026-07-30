package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 公告实体类
 * 存储全校公共公告和课程公告信息
 */
@Data
public class Announcement {
    private Integer id;               // 主键ID
    private String title;             // 公告标题
    private String content;           // 公告内容
    private Integer categoryId;       // 分类ID
    private String categoryName;      // 分类名称（关联查询字段）
    private Integer publisherId;      // 发布人ID
    private String publisherName;     // 发布人姓名（关联查询字段）
    private String publisherRole;     // 发布人角色（admin/teacher）
    private Integer scope;            // 发布范围：0全校 1学生 2教师 3管理员
    private Integer isTop;            // 是否置顶：0否 1是
    private Integer status;           // 状态：0待审核 1已发布 2已驳回 3已下架
    private String rejectReason;      // 驳回原因
    private Integer courseId;         // 关联课程ID（课程公告专用，可为空）
    private String courseName;        // 课程名称（关联查询字段）
    private LocalDateTime publishTime; // 发布时间
    private LocalDateTime createTime;  // 创建时间
    private LocalDateTime updateTime;  // 更新时间
}
