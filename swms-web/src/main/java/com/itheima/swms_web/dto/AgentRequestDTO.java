package com.itheima.swms_web.dto;

import lombok.Data;

/**
 * 发送给Python Agent服务的请求体
 */
@Data
public class AgentRequestDTO {
    // 用户输入的提问文本
    private String user_input;
    // 认证token
    private String token;
    // 会话id
    private String session_id;
}