package com.itheima.swms_web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP客户端配置，用于调用Python Agent服务
 */
@Configuration
public class RestConfig {

    /**
     * 创建RestTemplate实例，用于发送http post请求访问python接口
     * @return RestTemplate对象
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}