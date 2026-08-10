package com.itheima.swms_web.controller;

import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一修改密码接口（学生/教师/管理员共用）
 * 根据JWT token中的role自动调用对应角色的Service
 */
@RestController
@RequestMapping("/api/password")
public class PasswordController {

    @Resource
    private StudentService studentService;
    @Resource
    private TeacherService teacherService;
    @Resource
    private AdminService adminService;

    /**
     * 修改密码
     * 前端只需传 oldPassword 和 newPassword，后端根据JWT中的role自动判断角色
     * @param oldPassword 原密码
     * @param newPassword 新密码
     */
    @PostMapping("/change")
    public Result<Map<String, Object>> changePassword(String oldPassword, String newPassword,
                                                      HttpServletRequest request) {
        // 1. 从JWT获取用户ID和角色
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        String role = JwtUtil.getCurrentRole(request);

        // 2. 根据角色调用对应Service修改密码
        int res;
        switch (role == null ? "" : role) {
            case "student":
                res = studentService.changePassword(userId, oldPassword, newPassword);
                break;
            case "teacher":
                res = teacherService.changePassword(userId, oldPassword, newPassword);
                break;
            case "admin":
                res = adminService.changePassword(userId, oldPassword, newPassword);
                break;
            default:
                return Result.fail(403, "未知角色，无法修改密码");
        }

        // 3. 统一处理返回结果
        if (res == 1) {
            Map<String, Object> map = new HashMap<>();
            map.put("msg", "密码修改成功");
            return Result.success(map);
        } else if (res == 2) {
            return Result.fail(400, "原密码错误");
        } else {
            return Result.fail(400, "修改失败");
        }
    }
}
