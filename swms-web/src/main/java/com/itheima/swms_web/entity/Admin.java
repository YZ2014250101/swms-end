package com.itheima.swms_web.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class Admin extends Person {
    private Integer id;
    private String adminId;
    private String role;
}
