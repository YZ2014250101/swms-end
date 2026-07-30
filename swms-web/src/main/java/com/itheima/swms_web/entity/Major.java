package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 专业实体类
 */
@Data
public class Major {
    private Integer id;
    private String name;
    private String code;
    private Integer departmentId;
    private String departmentName;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
