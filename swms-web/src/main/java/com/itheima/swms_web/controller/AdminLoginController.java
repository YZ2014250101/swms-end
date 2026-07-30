package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.service.AdminService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.ui.Model;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/admin")
public class AdminLoginController {
    @Resource
    private AdminService adminService;

    @GetMapping("/login")
    public String toAdminLogin(HttpServletRequest request, Model model, HttpSession session){
        // 把session里的msg转移到model，随后清除session，避免刷新重复显示
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "admin/login";
    }
    // 管理员注册限制：实际项目仅初始超级管理员可访问，普通管理员无注册权限

    @PostMapping("/doLogin")
    public String doLogin(String username,String password,HttpSession session, Model model){
        Admin admin = adminService.login(username,password);
        if(admin == null){
            // 存入session错误信息
            session.setAttribute("msg","账号或密码错误！");
            return "redirect:/admin/login";
        }
        session.setAttribute("loginUser",admin);
        session.setAttribute("role","admin");
        return "redirect:/admin/myInfo";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        session.invalidate();
        return "redirect:/";
    }

    //检查是否登录
    @GetMapping("/checkLogin")
    @ResponseBody // 把返回值转为JSON
    public Map<String,Object> checkLogin(HttpSession session){
        Map<String,Object> map = new HashMap<>();
        Object user = session.getAttribute("loginUser");
        map.put("login", user != null);
        map.put("role", session.getAttribute("role"));
        return map;
    }
}