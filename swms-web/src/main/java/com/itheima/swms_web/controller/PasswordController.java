package com.itheima.swms_web.controller;

import com.itheima.swms_web.dto.PasswordDTO;
import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一修改密码接口（学生/教师/管理员共用）
 * 根据JWT token中的role自动调用对应角色的Service
 */
@RestController
@RequestMapping("/api/common/password")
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
    // 规范：修改资源用 @PutMapping，路径统一为 /password/change    
    @PutMapping("/change")
    public Result<Map<String, Object>> changePassword(
            @RequestBody PasswordDTO dto,
            HttpServletRequest request
    ) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        String role = JwtUtil.getCurrentRole(request);
        // 直接从DTO拿前端JSON数据
        String oldPassword = dto.getOldPassword();
        String newPassword = dto.getNewPassword();

        int res;
        String userRole = role == null ? "" : role;
        switch (userRole) {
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

        if (res == 1) {
            Map<String, Object> map = new HashMap<>();
            map.put("msg", "密码修改成功，请重新登录");
            return Result.success(map);
        } else if (res == 2) {
            return Result.fail(400, "原密码错误");
        } else {
            return Result.fail(400, "修改失败");
        }
    }
}
