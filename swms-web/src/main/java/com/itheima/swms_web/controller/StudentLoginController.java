package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.service.StudentService;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
@Controller
@RequestMapping("/student")
public class StudentLoginController {
    @Resource
    private StudentService studentService;

    // 登录页面
    @GetMapping("/login")
    public String loginPage(){
        return "student/login";
    }

    // 注册页面
    @GetMapping("/register")
    public String registerPage(){
        return "student/register";
    }

    // 执行登录
    @PostMapping("/doLogin")
    public String doLogin(String username, String password, HttpSession session, Model model){
        Student loginStu = studentService.login(username, password);
        if(loginStu == null){
            model.addAttribute("msg","账号或密码错误");
            return "student/login";
        }
        //验证账号状态
        if(loginStu.getStatus()==0){
            model.addAttribute("msg","账号状态异常，请联系管理员");
            return "student/login";
        }
        // 存入会话：登录用户 + 角色标识
        session.setAttribute("loginUser", loginStu);
        session.setAttribute("role", "student");
        // 学生登录后跳转个人信息页
        return "redirect:/student/myInfo";
    }

    // 执行注册
    @PostMapping("/doRegister")
    public String doRegister(Student student, Model model){
        // 查重：学号、账号不能重复
        if(studentService.getByStudentId(student.getStudentId()) != null){
            model.addAttribute("msg","该学号已被注册");
            return "student/register";
        }
        if(studentService.getByUsername(student.getUsername()) != null){
            model.addAttribute("msg","该登录账号已存在");
            return "student/register";
        }
        studentService.register(student);
        model.addAttribute("msg","注册成功，请登录");
        return "student/login";
    }



    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletResponse response){
        session.invalidate();
        // 登出清空缓存
        response.setHeader("Clear-Site-Data", "cache,storage");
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