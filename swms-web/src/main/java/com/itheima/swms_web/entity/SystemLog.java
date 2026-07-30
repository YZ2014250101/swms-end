package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 系统日志实体类
 */
@Data
public class SystemLog {
    private Integer id;
    private String type;
    private String username;
    private String role;
    private String action;
    private String ip;
    private String detail;
    private Integer status;
    private LocalDateTime createTime;
}
