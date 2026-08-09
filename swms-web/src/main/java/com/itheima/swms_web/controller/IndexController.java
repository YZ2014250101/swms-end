package com.itheima.swms_web.controller;

import com.itheima.swms_web.util.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class IndexController {

    /**
     * 健康检查接口（前后端分离后，首页由Vue前端渲染）
     */
    @GetMapping("/api/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> map = new HashMap<>();
        map.put("status", "running");
        map.put("service", "swms-web");
        return Result.success(map);
    }
}
