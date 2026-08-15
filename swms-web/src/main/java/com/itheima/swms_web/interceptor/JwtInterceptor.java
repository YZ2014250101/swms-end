package com.itheima.swms_web.interceptor;

import com.itheima.swms_web.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT统一拦截器
 * 1. 放行登录、注销、验证码接口，无需Token校验
 * 2. 校验Token有效性，未登录返回401
 * 3. 根据JWT解析的role做接口访问权限控制（替代旧Session拦截器）
 */
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {

        String uri = request.getRequestURI();

        // ========== 1. 白名单放行：无需登录校验的接口 ==========
        // 放行登录、注销、验证码接口
        // 放行 /api/ai/ask 接口，用于调用AI Agent服务
        if (uri.endsWith("/login")
                || uri.endsWith("/logout")
                || uri.contains("/captcha")
                || uri.contains("/api/ai/ask")
                || uri.contains("/api/ai/aiPage")) {
            return true;
        }
        
        // ========== 2. 校验JWT Token是否有效 ==========
        String token = JwtUtil.extractToken(request);
        //新增打印，看后端拿到的Authorization头原始内容
        String authHeader = request.getHeader("Authorization");
        System.out.println("====Spring拦截器====");
        System.out.println("原始Authorization头："+authHeader);
        System.out.println("extractToken解析出来token："+token);     
        if (token == null || !JwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或token已失效，请重新登录\",\"data\":null}");
            return false;
        }

        // 解析token中的用户ID和角色
        Integer userId = JwtUtil.getUserId(token);
        String role = JwtUtil.getRole(token);
        request.setAttribute("userId", userId);
        request.setAttribute("role", role);
        
        // ========== 3. 角色权限访问控制 ==========
        // 学生仅允许访问 包含 /student/ 和/common/ 的接口
        if ("student".equals(role)) {
            if (!uri.contains("/student/") && !uri.contains("/common/")) {
                return noPermission(response);
            }
        }
        // 教师仅允许访问 包含 /teacher/ 和/common/ 的接口
        else if ("teacher".equals(role)) {
            if (!uri.contains("/teacher/") && !uri.contains("/common/")) {
                return noPermission(response);
            }
        }
        // 管理员仅允许访问 包含 /admin/ 和/common/ 的接口
        else if ("admin".equals(role)) {
            if (!uri.contains("/admin/") && !uri.contains("/common/")) {    
                return noPermission(response);
            }
        }
        // 未知角色直接拒绝
        else {
            return noPermission(response);
        }

        return true;
    }

    /**
     * 封装无权限返回JSON（前端Vue接收）
     */
    private boolean noPermission(HttpServletResponse response) throws Exception {
        response.setStatus(403);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"msg\":\"当前账号无权限访问该资源\",\"data\":null}");
        return false;
    }
}