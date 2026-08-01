package com.itheima.swms_web.config;
import com.itheima.swms_web.interceptor.LoginInterceptor;
import com.itheima.swms_web.interceptor.VisitLogInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;
import java.util.Objects;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private VisitLogInterceptor visitLogInterceptor;

    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        // 登录拦截器
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/student/**","/teacher/**","/admin/**")
                .excludePathPatterns(
                        "/student/login","/student/register",
                        "/student/doLogin","/student/doRegister",
                        "/teacher/login","/teacher/register",
                        "/teacher/doLogin","/teacher/doRegister",
                        "/admin/login","/admin/doLogin"
                );

        // 访问记录拦截器（拦截所有请求）
        registry.addInterceptor(Objects.requireNonNull(visitLogInterceptor))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/css/**","/js/**","/images/**","/fonts/**","/uploads/**","/favicon.ico"
                );
    }
}
