package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/teacher")
public class TeacherLoginController {
    @Resource
    private TeacherService teacherService;

    /**
     * 教师登录，校验账号密码后签发JWT token
     */
    @PostMapping("/doLogin")
    public Result<Map<String, Object>> doLogin(String username, String password) {
        Teacher teacher = teacherService.login(username, password);
        if (teacher == null) {
            return Result.fail(400, "用户名或密码错误！");
        }
        // 签发JWT token
        String token = JwtUtil.generateToken(teacher.getId(), "teacher");
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("role", "teacher");
        map.put("userId", teacher.getId());
        map.put("name", teacher.getName());
        map.put("teacherId", teacher.getTeacherId());
        return Result.success(map);
    }

    /**
     * 教师注册
     */
    @PostMapping("/doRegister")
    public Result<Map<String, Object>> doRegister(Teacher teacher) {
        teacherService.register(teacher);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "注册成功，请登录");
        return Result.success(map);
    }

    /**
     * 退出登录（JWT无状态，前端丢弃token即可）
     */
    @GetMapping("/logout")
    public Result<Map<String, Object>> logout() {
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "退出成功");
        return Result.success(map);
    }

    /**
     * 检查是否登录：从请求头解析JWT token
     */
    @GetMapping("/checkLogin")
    public Result<Map<String, Object>> checkLogin(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        String role = JwtUtil.getCurrentRole(request);
        Map<String, Object> map = new HashMap<>();
        if (userId != null) {
            map.put("login", true);
            map.put("role", role);
            map.put("userId", userId);
            return Result.success(map);
        } else {
            map.put("login", false);
            return Result.success(map);
        }
    }
}
