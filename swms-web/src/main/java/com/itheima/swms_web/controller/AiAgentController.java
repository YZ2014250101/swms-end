package com.itheima.swms_web.controller;
import com.itheima.swms_web.util.JwtUtil;

import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.service.AgentService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.util.Result;
import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/ai")
public class AiAgentController {

    @Resource
    private AgentService agentService;
    @Resource
    private StudentService studentService;

    /**
     * 前端访问这个接口，发送问题给AI
     * POST /api/ai/ask
     * body: {"question":"你的问题"}
     */     
    @PostMapping("/ask")
    public Result<String> ask(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "Authorization", required = false) String token
    ) {
        String question = body.get("message");
        String sessionId = body.get("session_id");
        // 打印请求
        System.out.println("请求体啊啊："+body);
        // 打印sessionId
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = "default";
        }
        //打印token
        if (question == null || question.isBlank()) {
            return Result.fail(400,"问题不能为空");
        }
        String answer = agentService.callAiAgent(question,sessionId,token);
        return Result.success(answer);
    }
    // 根据id查询学生
    @GetMapping("/student/{id}")
    public Result<Student> getStudentById(@PathVariable Integer id){
        Student student = studentService.findById(id);
        return Result.success(student);
    }
    //查询所有学生
    @GetMapping("/student/all")
    public Result<List<Student>> getAllStudents(){
        List<Student> students = studentService.findAll();
        return Result.success(students);
    }
    //根据姓名查询学生
    @GetMapping("/student/name/{name}")
    public Result<List<Student>> getStudentsByName(@PathVariable String name){
        List<Student> students = studentService.findByName(name);
        return Result.success(students);
    }
    //传入jwttoken，返回token中的用户信息
    @GetMapping("/token")
    public Result<Map<String, Object>> verifyToken(@RequestHeader("Authorization") String token){
        // 打印token
        System.out.println("啊啊啊啊啊啊："+token);
        // 去除Bearer前缀（有的前端会带上 Bearer ）
        // 打印token
        try {
            // 去除Bearer前缀（有的前端会带上 Bearer ）
            String realToken = token;
            // 打印token
            if (realToken.startsWith("Bearer ")){
                realToken = realToken.substring(7);
            }
            // 打印token
                    // 解析token中的用户ID和角色
            Integer userId = JwtUtil.getUserId(realToken);
            String role = JwtUtil.getRole(realToken);
            // 打印用户ID和角色
            Map<String, Object> claims = Map.of(
                    "userId", userId,
                    "role", role
            );
            return Result.success(claims);
        } catch (Exception e) {
            // token过期、签名错误、格式错误全部走到这里
            return Result.fail(401,"token无效或已过期");
        }
}

}