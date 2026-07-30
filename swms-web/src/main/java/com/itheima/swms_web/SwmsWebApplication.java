package com.itheima.swms_web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.itheima.swms_web.mapper")
public class SwmsWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(SwmsWebApplication.class, args);
    }
}