package com.itheima.swms_web.controller;

import com.itheima.swms_web.entity.Announcement;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.service.AnnouncementService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 公共公告查看接口（学生/教师/管理员共用）
 * 仅提供"查看"功能，发布/审核/删除等管理功能仍在各自角色Controller中
 */
@RestController
@RequestMapping("/api/common/announcement")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;
    @Resource
    private CourseService courseService;
    @Resource
    private TeacherService teacherService;

    /**
     * 系统公告列表（已发布的）
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Announcement> list = announcementService.findPublished();
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", list);
        map.put("tab", "all");
        return Result.success(map);
    }

    /**
     * 课程公告列表（根据角色自动获取对应课程）
     * 学生 → 已选课程的公告
     * 教师 → 所授课程的公告
     */
    @GetMapping("/courseList")
    public Result<Map<String, Object>> courseList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        String role = JwtUtil.getCurrentRole(request);

        List<Course> courses;
        switch (role == null ? "" : role) {
            case "student":
                courses = courseService.getSelectedCourseByStudentId(userId);
                break;
            case "teacher":
                courses = teacherService.getMyCourseList(userId);
                break;
            default:
                courses = new ArrayList<>();
        }

        List<Announcement> courseAnnouncements = new ArrayList<>();
        for (Course course : courses) {
            courseAnnouncements.addAll(announcementService.findByCourseId(course.getId()));
        }

        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", courseAnnouncements);
        map.put("myCourses", courses);
        map.put("tab", "course");
        return Result.success(map);
    }

    /**
     * 公告详情
     */
    @GetMapping("/detail")
    public Result<Map<String, Object>> detail(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcement", announcementService.findById(id));
        return Result.success(map);
    }
}
