package com.itheima.swms_web.controller;

import com.itheima.swms_web.dto.LoginDTO;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.LoginHelper;
import com.itheima.swms_web.util.Result;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * 统一认证接口（学生/教师/管理员共用）
 * 前端通过 role 参数区分角色：student / teacher / admin
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    @Resource
    private StudentService studentService;
    @Resource
    private TeacherService teacherService;
    @Resource
    private AdminService adminService;

    /**
     * 统一登录
     * @param dto 登录DTO
     * @param username 登录账号
     * @param password 密码
     * @param role 角色：student / teacher / admin
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        // 从dto中取值
        String username = dto.getUsername();
        
        String password = dto.getPassword();
        String role = dto.getRole();
        String code = dto.getCode();

        if (role == null || role.isEmpty()) {   
            return Result.fail(400, "请选择登录角色");
        }
        if (code == null || code.isEmpty()) {
            return Result.fail(400, "请输入验证码");
        }
        Map<String, Object> map = new HashMap<>();

        switch (role) {
            case "student": {
                @SuppressWarnings("null")
                Map<String, Object> loginResult = LoginHelper.loginWithToken(
                        username, password,
                        studentService::getByUsername,
                        Student::getId, "student");
                if (loginResult == null) {
                    return Result.fail(400, "学号或密码错误");
                }
                Student stu = (Student) loginResult.get("user");
                if (stu.getStatus() == 0) {
                    return Result.fail(400, "账号状态异常，请联系管理员");
                }
                map.put("token", loginResult.get("token"));
                map.put("role", "student");
                map.put("userId", stu.getId());
                map.put("name", stu.getName());
                map.put("studentId", stu.getStudentId());
                break;
            }
            case "teacher": {
                Teacher teacher = teacherService.login(username, password);
                if (teacher == null) {
                    return Result.fail(400, "用户名或密码错误");
                }
                map.put("token", JwtUtil.generateToken(teacher.getId(), "teacher"));
                map.put("role", "teacher");
                map.put("userId", teacher.getId());
                map.put("name", teacher.getName());
                map.put("teacherId", teacher.getTeacherId());
                break;
            }
            case "admin": {
                Admin admin = adminService.login(username, password);
                if (admin == null) {
                    return Result.fail(400, "账号或密码错误");
                }
                map.put("token", JwtUtil.generateToken(admin.getId(), "admin"));
                map.put("role", "admin");
                map.put("userId", admin.getId());
                map.put("name", admin.getName());
                map.put("adminId", admin.getAdminId());
                break;
            }
            default:
                return Result.fail(400, "未知角色：" + role);
        }

        return Result.success(map);
    }

    /**
     * 统一注册
     * @param role 角色：student / teacher（管理员不支持注册）
     * @param student 表单绑定（role=student时使用）
     * @param teacher 表单绑定（role=teacher时使用）
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(String role, Student student, Teacher teacher) {
        if (role == null || role.isEmpty()) {
            return Result.fail(400, "请选择注册角色");
        }

        Map<String, Object> map = new HashMap<>();

        switch (role) { 
            case "student":
                if (studentService.getByStudentId(student.getStudentId()) != null) {
                    return Result.fail(400, "该学号已被注册");
                }
                if (studentService.getByUsername(student.getUsername()) != null) {
                    return Result.fail(400, "该登录账号已存在");
                }
                studentService.register(student);
                break;
            case "teacher":
                teacherService.register(teacher);
                break;
            default:
                return Result.fail(400, "该角色不支持注册");
        }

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
     * 检查登录状态：从请求头解析JWT token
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
        } else {
            map.put("login", false);
        }
        return Result.success(map);
    }
}
