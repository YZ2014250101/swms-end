package com.itheima.swms_web.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class PasswordDTO {
    // 旧密码
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;
    // 新密码
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
