package com.itheima.swms_web.controller;

import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.CourseFile;
import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.service.CourseFileService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.ScheduleService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/student/study")
public class StudentCourseStudyController {
    @Resource
    private ScheduleService scheduleService;
    @Resource
    private CourseService courseService;
    @Resource
    private CourseFileService fileService;

    /**
     * 1. 个人课表页面
     */
    @GetMapping("/timetable")
    public String timetable(Model model, HttpSession session){
        Student loginStu = (Student) session.getAttribute("loginUser");
        if(loginStu == null){
            return "redirect:/student/login";
        }
        List<Schedule> scheduleList = scheduleService.getStudentSchedule(loginStu.getId());
        model.addAttribute("scheduleList", scheduleList);
        return "student/study/timetable";
    }

    /**
     * 2. 课程详情页面（课程简介、教师、上课时间地点、资料列表）
     */
    @GetMapping("/courseDetail")
    public String courseDetail(@RequestParam Integer courseId, Model model, HttpSession session){
        Student loginStu = (Student) session.getAttribute("loginUser");
        if(loginStu == null){
            return "redirect:/student/login";
        }
        // 课程基础信息
        Course course = courseService.selectCourseById(courseId);
        // 上课排课信息
        List<Schedule> scheduleList = scheduleService.getScheduleByCourseId(courseId);
        // 课程资料列表
        List<CourseFile> fileList = fileService.getFileListByCourse(courseId);

        model.addAttribute("course", course);
        model.addAttribute("scheduleList", scheduleList);
        model.addAttribute("fileList", fileList);
        return "student/study/courseDetail";
    }

    /**
     * 3. 文件下载接口
     */
    @GetMapping("/download")
    public void download(@RequestParam Integer fileId, HttpServletResponse response) throws Exception{
        CourseFile file = fileService.getFileById(fileId);
        File targetFile = new File(file.getSavePath());
        if(!targetFile.exists()){
            response.getWriter().write("文件不存在！");
            return;
        }
        // 设置下载头
        String fileName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8);
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);

        try(FileInputStream fis = new FileInputStream(targetFile);
            OutputStream os = response.getOutputStream()){
            byte[] buf = new byte[1024*4];
            int len;
            while((len = fis.read(buf)) != -1){
                os.write(buf,0,len);
            }
        }
    }
}