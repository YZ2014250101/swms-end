package com.itheima.swms_web.interceptor;

import com.itheima.swms_web.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT拦截器：校验请求头中的Authorization token
 * 验证通过后将userId和role存入request属性，供Controller使用
 */
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {

        // 从请求头提取token
        String token = JwtUtil.extractToken(request);

        // token为空或无效，返回401 JSON
        if (token == null || !JwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"msg\":\"未登录或token已失效，请重新登录\",\"data\":null}");
            return false;
        }

        // 验证通过，将userId和role存入request属性，Controller可通过request.getAttribute获取
        Integer userId = JwtUtil.getUserId(token);
        String role = JwtUtil.getRole(token);
        request.setAttribute("userId", userId);
        request.setAttribute("role", role);

        return true;
    }
}
