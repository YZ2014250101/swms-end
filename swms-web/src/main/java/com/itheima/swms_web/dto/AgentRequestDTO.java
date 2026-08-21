package com.itheima.swms_web.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 发送给Python Agent服务的请求体
 */
@Data
public class AgentRequestDTO {
    // 用户输入的提问文本
    private String user_input;
    // 认证token
    @NotBlank(message = "token不能为空")
    private String token;
    // 会话id
    @NotBlank(message = "会话id不能为空")
    private String session_id;
}