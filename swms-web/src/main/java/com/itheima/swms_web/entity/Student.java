package com.itheima.swms_web.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Student extends Person {
    private Integer id;
    private String studentId;
    private String major;
    private Integer status;
}
