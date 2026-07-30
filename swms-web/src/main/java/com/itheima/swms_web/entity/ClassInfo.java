package com.itheima.swms_web.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 班级实体类
 */
@Data
public class ClassInfo {
    private Integer id;
    private String name;
    private String code;
    private Integer majorId;
    private String majorName;
    private Integer departmentId;
    private String departmentName;
    private Integer counselorId;
    private String counselorName;
    private Integer studentCount;
    private String remark;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
