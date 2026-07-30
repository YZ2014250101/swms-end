package com.itheima.swms_web.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Teacher extends Person {
    private Integer id;
    private String teacherId;
    private String department;
    private String title;
    private Integer status;
}
