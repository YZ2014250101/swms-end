package com.itheima.swms_web.entity;

import lombok.Data;


/**
 * 访问日志实体类
 */
@Data
public class VisitLog {
    private Integer id;
    private String visitDate;       // 访问日期（yyyy-MM-dd）
    private String visitTime;       // 访问时间（yyyy-MM-dd HH:mm:ss）
    private String url;             // 访问URL
    private String ip;              // 访问者IP
    private String userAgent;       // 浏览器标识
    private String sessionId;       // 会话ID
    private String userId;          // 业务编号（studentId/teacherId/adminId）
    private String username;        // 用户名（如已登录）
    private String role;            // 角色（student/teacher/admin）
}
