package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.LoginHelper;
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
@RequestMapping("/api/student")
public class StudentLoginController {
    @Resource
    private StudentService studentService;

    /**
     * 学生登录，校验账号密码后签发JWT token
     */
    @PostMapping("/doLogin")
    public Result<Map<String, Object>> doLogin(String username, String password) {
        // 调用工具类：查询学生、校验密码、生成token、绑定role=student
        @SuppressWarnings("null")
        Map<String, Object> loginResult = LoginHelper.loginWithToken(
                username,
                password,
                studentService::getByUsername,  // 传入根据账号查询的方法
                Student::getId,                   // 提取学生主键ID
                "student"                         // 角色标识
        );
        System.out.println(loginResult);
        // 账号密码错误
        if (loginResult == null) {
            return Result.fail(400, "学号或密码错误");
        }

        // 获取登录学生对象，校验账号状态
        Student loginStu = (Student) loginResult.get("user");
        if (loginStu.getStatus() == 0) {
            return Result.fail(400, "账号状态异常，请联系管理员");
        }

        // 返回给前端的包装Map
        Map<String, Object> respMap = loginResult;
        respMap.put("userId", loginStu.getId());
        respMap.put("name", loginStu.getName());
        respMap.put("studentId", loginStu.getStudentId());

        return Result.success(respMap);
    }

    /**
     * 学生注册
     */
    @PostMapping("/doRegister")
    public Result<Map<String, Object>> doRegister(Student student) {
        // 查重：学号、账号不能重复
        if (studentService.getByStudentId(student.getStudentId()) != null) {
            return Result.fail(400, "该学号已被注册");
        }
        if (studentService.getByUsername(student.getUsername()) != null) {
            return Result.fail(400, "该登录账号已存在");
        }
        studentService.register(student);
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
