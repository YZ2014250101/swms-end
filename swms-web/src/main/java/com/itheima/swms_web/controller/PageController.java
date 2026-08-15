package com.itheima.swms_web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // 访问地址：http://127.0.0.1:8080/api/ai/aiPage
    @GetMapping("/api/ai/aiPage")
    public String aiChatPage(){
        // 返回模板文件名 ai‑chat.html
        return "aichat";
    }
}