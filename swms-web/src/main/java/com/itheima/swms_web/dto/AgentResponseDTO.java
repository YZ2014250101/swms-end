package com.itheima.swms_web.dto;

import lombok.Data;

/**
 * Python Agent返回的响应报文
 */
@Data
public class AgentResponseDTO {
    private Integer code;
    private String msg;
    private AgentData data;

    @Data
    public static class AgentData {
        // AI返回的回答内容
        private String answer;
    }
}