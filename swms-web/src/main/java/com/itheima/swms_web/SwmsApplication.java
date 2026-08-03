package com.itheima.swms_web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
@MapperScan("com.itheima.swms_web.mapper")
public class SwmsApplication {
    public static void main(String[] args) {
        // 加载项目根目录.env文件，生产环境无文件不会报错
        Dotenv dotenv = Dotenv.configure()
                .directory("./")
                .ignoreIfMissing()
                .load();
        // 将环境变量注入系统属性，yml ${} 可以读取
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(SwmsApplication.class, args);
    }
}