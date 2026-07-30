package com.itheima.swms_web.interceptor;
import org.springframework.lang.NonNull;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull   Object handler) throws Exception {

        // 禁用浏览器缓存（解决后退缓存漏洞）
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        // 获取当前请求路径
        String uri = request.getRequestURI();

        // 获取登录角色
        String role = (String) request.getSession().getAttribute("role");

        // 1. 未登录直接拦截
        if (role == null) {
            response.sendRedirect("/");
            return false;
        }
        // 只要以 / 开头，以 /logout 结尾的放行
        if(uri.endsWith("/logout")){
            return true;
        }

        // 2. 学生只能访问 /student/**
        if (role.equals("student")) {
            if (!uri.startsWith("/student/")) {
                response.sendRedirect("/noPermission.html");
                return false;
            }
        }

        // 3. 教师只能访问 /teacher/**
        if (role.equals("teacher")) {
            if (!uri.startsWith("/teacher/")) {
                response.sendRedirect("/noPermission.html");
                return false;
            }
        }

        // 4. 管理员只能访问 /admin/**
        if (role.equals("admin")) {
            if (!uri.startsWith("/admin/")) {
                response.sendRedirect("/noPermission.html");
                return false;
            }
        }

        return true;
    }
}