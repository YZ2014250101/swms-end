package com.itheima.swms_web.interceptor;

import com.itheima.swms_web.entity.VisitLog;
import com.itheima.swms_web.mapper.VisitLogMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.lang.NonNull;

/**
 * 网站访问记录拦截器
 * 记录每次HTTP请求到visit_log表
 */
@Component
public class VisitLogInterceptor implements HandlerInterceptor {

    @Resource
    private VisitLogMapper visitLogMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        try {
            String uri = request.getRequestURI();

            // 排除静态资源
            if (uri.startsWith("/css") || uri.startsWith("/js") || uri.startsWith("/images")
                    || uri.startsWith("/fonts") || uri.startsWith("/uploads") || uri.equals("/favicon.ico")) {
                return true;
            }

            // 排除非GET请求（POST表单提交等不记录）
            if (!"GET".equalsIgnoreCase(request.getMethod())) {
                return true;
            }

            // 排除AJAX/fetch请求：浏览器页面导航的Accept头包含text/html
            String accept = request.getHeader("Accept");
            if (accept == null || !accept.contains("text/html")) {
                return true;
            }

            // 排除已知的API/校验接口
            if (uri.contains("/checkLogin") || uri.contains("/logout")) {
                return true;
            }

            VisitLog log = new VisitLog();
            log.setVisitDate(LocalDate.now().format(DATE_FMT));
            log.setVisitTime(LocalDateTime.now().format(TIME_FMT));
            log.setUrl(uri);
            log.setIp(getClientIp(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            log.setSessionId(request.getSession().getId());

            // 获取登录用户信息
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object loginUser = session.getAttribute("loginUser");
                if (loginUser != null) {
                    String className = loginUser.getClass().getSimpleName().toLowerCase();
                    log.setRole(className);
                    // 根据角色获取业务编号（studentId/teacherId/adminId）
                    String getterName = "get" + className.substring(0,1).toUpperCase() + className.substring(1) + "Id";
                    try {
                        java.lang.reflect.Method getId = loginUser.getClass().getMethod(getterName);
                        Object id = getId.invoke(loginUser);
                        if (id != null) log.setUserId(id.toString());
                    } catch (Exception e) {
                        // skip
                    }
                    
                    // 获取用户名
                    try {
                        java.lang.reflect.Method m = loginUser.getClass().getMethod("getName");
                        Object name = m.invoke(loginUser);
                        if (name != null) log.setUsername(name.toString());
                    } catch (Exception e) {
                        try {
                            java.lang.reflect.Method m = loginUser.getClass().getMethod("getUsername");
                            Object name = m.invoke(loginUser);
                            if (name != null) log.setUsername(name.toString());
                        } catch (Exception ex) {
                            // skip
                        }
                    }
                }
            }

            visitLogMapper.insertVisitLog(log);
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
