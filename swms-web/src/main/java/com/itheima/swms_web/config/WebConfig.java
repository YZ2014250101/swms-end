package com.itheima.swms_web.config;
import com.itheima.swms_web.interceptor.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.lang.NonNull;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(@NonNull InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                // 拦截所有管理路径
                .addPathPatterns("/student/**","/teacher/**","/admin/**")
                // 放行登录、注册页面与提交接口
                .excludePathPatterns(
                        "/student/login","/student/register",
                        "/student/doLogin","/student/doRegister",
                        "/teacher/login","/teacher/register",
                        "/teacher/doLogin","/teacher/doRegister",
                        "/admin/login","/admin/doLogin"
                );
    }
}