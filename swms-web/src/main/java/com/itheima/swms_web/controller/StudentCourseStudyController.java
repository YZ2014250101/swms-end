package com.itheima.swms_web.controller;

import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.CourseFile;
import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.service.CourseFileService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.ScheduleService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student/study")
public class StudentCourseStudyController {
    @Resource
    private ScheduleService scheduleService;
    @Resource
    private CourseService courseService;
    @Resource
    private CourseFileService fileService;

    /**
     * 个人课表
     */
    @GetMapping("/timetable")
    public Result<Map<String, Object>> timetable(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Schedule> scheduleList = scheduleService.getStudentSchedule(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("scheduleList", scheduleList);
        return Result.success(map);
    }

    /**
     * 课程详情（课程简介、教师、上课时间地点、资料列表）
     */
    @GetMapping("/courseDetail")
    public Result<Map<String, Object>> courseDetail(@RequestParam Integer courseId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.selectCourseById(courseId);
        List<Schedule> scheduleList = scheduleService.getScheduleByCourseId(courseId);
        List<CourseFile> fileList = fileService.getFileListByCourse(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        map.put("scheduleList", scheduleList);
        map.put("fileList", fileList);
        return Result.success(map);
    }

    /**
     * 文件下载
     */
    @GetMapping("/download")
    public void download(@RequestParam Integer fileId, HttpServletRequest request, HttpServletResponse response) throws Exception {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            response.setStatus(401);
            return;
        }
        CourseFile file = fileService.getFileById(fileId);
        File targetFile = new File(file.getSavePath());
        if (!targetFile.exists()) {
            response.getWriter().write("文件不存在！");
            return;
        }
        String fileName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        try (FileInputStream fis = new FileInputStream(targetFile);
             OutputStream os = response.getOutputStream()) {
            byte[] buf = new byte[1024 * 4];
            int len;
            while ((len = fis.read(buf)) != -1) {
                os.write(buf, 0, len);
            }
        }
    }
}
