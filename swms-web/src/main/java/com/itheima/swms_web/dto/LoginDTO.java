package com.itheima.swms_web.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String role;
    private String username;
    private String password;
    private String code;
}