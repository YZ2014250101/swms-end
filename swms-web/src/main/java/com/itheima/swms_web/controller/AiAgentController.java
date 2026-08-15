package com.itheima.swms_web.controller;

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
        //打印token
        if (question == null || question.isBlank()) {
            return Result.fail(400,"问题不能为空");
        }
        String answer = agentService.callAiAgent(question,token.replace("Bearer ", ""));
        return Result.success(answer);
    }
    // 根据id查询学生
    @GetMapping("/student/{id}")
    public Result<Student> getStudentById(@PathVariable Integer id){
        Student student = studentService.findById(id);
        return Result.success(student);
    }

}