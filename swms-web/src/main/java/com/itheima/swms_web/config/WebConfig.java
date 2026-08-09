package com.itheima.swms_web.config;
import com.itheima.swms_web.interceptor.JwtInterceptor;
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
        // JWT拦截器：拦截所有/api/**接口，校验Authorization请求头中的token
        registry.addInterceptor(new JwtInterceptor())
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        // 健康检查、登录、注册、检查登录状态不需要token
                        "/api/health",
                        "/api/student/doLogin","/api/student/doRegister","/api/student/checkLogin",
                        "/api/teacher/doLogin","/api/teacher/doRegister","/api/teacher/checkLogin",
                        "/api/admin/doLogin","/api/admin/checkLogin"
                );

        // 访问记录拦截器（拦截所有请求）
        registry.addInterceptor(Objects.requireNonNull(visitLogInterceptor))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/css/**","/js/**","/images/**","/fonts/**","/uploads/**","/favicon.ico"
                );
    }
}
