package com.itheima.swms_web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.github.cdimascio.dotenv.Dotenv;

import java.io.File;
import java.net.URL;
import java.nio.file.Paths;

@SpringBootApplication
@MapperScan("com.itheima.swms_web.mapper")
public class SwmsApplication {
    public static void main(String[] args) {
        // 加载.env并注入系统属性，供 application.yml 中 ${} 占位符读取
        Dotenv.configure()
                .directory(resolveEnvDirectory())
                .ignoreIfMissing()
                .load()
                .entries()
                .forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(SwmsApplication.class, args);
    }

    /**
     * 定位 .env 文件所在目录
     * 优先使用当前工作目录；若不存在则依据类编译位置(target/classes)向上两级推导项目根目录，
     * 这样在 IDE 中即使工作目录不是项目根也能正确加载 .env。
     * 生产环境无 .env 文件不会报错（由容器注入环境变量）。
     */
    private static String resolveEnvDirectory() {
        // 1. 当前工作目录
        if (new File(".env").exists()) {
            return ".";
        }
        // 2. 由 target/classes 向上两级定位项目根目录
        URL classes = SwmsApplication.class.getClassLoader().getResource("");
        if (classes != null && "file".equals(classes.getProtocol())) {
            try {
                File projectRoot = Paths.get(classes.toURI()).toFile().getParentFile().getParentFile();
                if (projectRoot != null && new File(projectRoot, ".env").exists()) {
                    return projectRoot.getAbsolutePath();
                }
            } catch (Exception ignored) {
            }
        }
        // 3. 兜底：当前目录
        return ".";
    }
}