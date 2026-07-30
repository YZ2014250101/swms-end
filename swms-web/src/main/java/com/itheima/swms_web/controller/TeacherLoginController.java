package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.service.TeacherService;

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
@RequestMapping("/teacher")
public class TeacherLoginController {
    @Resource
    private TeacherService teacherService;

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model, HttpSession session){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "teacher/login";
    }
    @GetMapping("/register")
    public String registerPage(){
        return "teacher/register";
    }
    @PostMapping("/doLogin")
    public String doLogin(String username,String password,HttpSession session){
        Teacher teacher = teacherService.login(username,password);
        if(teacher == null) {
            session.setAttribute("msg", "用户名或密码错误！");
            return "redirect:/teacher/login";
        }
        session.setAttribute("loginUser",teacher);
        session.setAttribute("role","teacher");
        return "redirect:/teacher/myInfo"; // 教师默认查看学生列表
    }
    @PostMapping("/doRegister")
    public String doRegister(Teacher teacher){
        teacherService.register(teacher);
        return "redirect:/teacher/login";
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