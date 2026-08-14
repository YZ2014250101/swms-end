package com.itheima.swms_web.interceptor;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;


import com.itheima.swms_web.entity.VisitLog;
import com.itheima.swms_web.mapper.VisitLogMapper;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.TeacherService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.lang.NonNull;

/**
 * 网站访问记录拦截器
 * 记录每次 /api/** 请求到 visit_log 表（前后端分离模式）
 */
@Component
public class VisitLogInterceptor implements HandlerInterceptor {

    @Resource
    private VisitLogMapper visitLogMapper;
    @Resource
    private StudentService studentService;
    @Resource
    private TeacherService teacherService;
    @Resource
    private AdminService adminService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        try {
            String uri = request.getRequestURI();

                    // =========新增：白名单接口不记录访问日志=========
            if (uri.endsWith("/login")
                    || uri.endsWith("/logout")
                    || uri.contains("/captcha")) {
                return true;
            }
            // 只记录 /api/** 接口请求（前后端分离后前端所有请求都走 /api/）
            if (!uri.startsWith("/api/")) {
                return true;
            }

            // 排除健康检查
            if (uri.equals("/api/health")) {
                return true;
            }

            VisitLog log = new VisitLog();
            log.setVisitDate(LocalDate.now().format(DATE_FMT));
            log.setVisitTime(LocalDateTime.now().format(TIME_FMT));
            log.setUrl(uri);
            log.setIp(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            // 从 JWT token 获取用户信息
            Integer userId = JwtUtil.getCurrentUserId(request);
            String role = JwtUtil.getCurrentRole(request);
            
            
            if (userId != null) {
                log.setUserId(String.valueOf(userId));
                log.setRole(role);
                // 根据角色查库获取用户姓名
                String name = null;
                switch (role == null ? "" : role) {
                    case "student":
                        Student stu = studentService.findById(userId);
                        if (stu != null) name = stu.getName();
                        break;
                    case "teacher":
                        Teacher tea = teacherService.findById(userId);
                        if (tea != null) name = tea.getName();
                        break;
                    case "admin":
                        Admin admin = adminService.findById(userId);
                        if (admin != null) name = admin.getName();
                        break;
                }
                log.setUsername(name);
            }

            // 用 token 尾段作为会话标识（无 token 时为 null）
            String token = JwtUtil.extractToken(request);
            if (token != null && token.length() > 16) {
                log.setSessionId(token.substring(token.length() - 16));
            }
            visitLogMapper.insertVisitLog(log);
            System.out.println(log);
        } catch (Exception e) {
            // 访问记录失败不影响正常请求
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
