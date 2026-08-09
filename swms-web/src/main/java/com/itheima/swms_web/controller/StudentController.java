package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Grade;
import com.itheima.swms_web.entity.Student;

import com.itheima.swms_web.entity.Announcement;
import com.itheima.swms_web.entity.Attendance;
import com.itheima.swms_web.entity.Homework;
import com.itheima.swms_web.entity.HomeworkSubmission;
import com.itheima.swms_web.entity.ExamSchedule;

import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.SystemConfigService;
import com.itheima.swms_web.service.SemesterService;
import com.itheima.swms_web.service.AnnouncementService;
import com.itheima.swms_web.service.GradeService;
import com.itheima.swms_web.service.AttendanceService;
import com.itheima.swms_web.service.HomeworkService;
import com.itheima.swms_web.service.ExamScheduleService;
import com.itheima.swms_web.service.ScheduleService;
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    @Resource
    private StudentService studentService;
    @Resource
    private CourseService courseService;
    @Resource
    private SystemConfigService systemConfigService;
    @Resource
    private SemesterService semesterService;
    @Resource
    private AnnouncementService announcementService;
    @Resource
    private GradeService gradeService;
    @Resource
    private AttendanceService attendanceService;
    @Resource
    private HomeworkService homeworkService;
    @Resource
    private ExamScheduleService examScheduleService;
    @Resource
    private ScheduleService scheduleService;

    @GetMapping("/myInfo")
    public Result<Student> getInfo(HttpServletRequest request) {
        // 从JWT token中获取用户ID
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Student stu = studentService.findById(userId);
        if (stu == null) {
            return Result.fail(404, "用户信息不存在");
        }
        // 直接返回学生实体，自动序列化JSON
        return Result.success(stu);
    }

    @GetMapping("/courseList")
    public Result<Map<String, Object>> courseList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> allCourse = courseService.selectAllCourse();
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", allCourse);
        map.put("globalSelectable", systemConfigService.getGlobalSelectable());
        map.put("selectStartTime", systemConfigService.getSelectStartTime());
        map.put("selectEndTime", systemConfigService.getSelectEndTime());
        map.put("inSelectTimeRange", systemConfigService.isInSelectTimeRange());
        return Result.success(map);
    }

    @GetMapping("/selectCourse")
    public Result<Map<String, Object>> selectCourse(Integer courseId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        int res = courseService.selectCourse(userId, courseId);
        String msg;
        if (res == 1) {
            msg = "选课成功！";
        } else if (res == 2) {
            msg = "选课失败，课程人数已满";
        } else if (res == 3) {
            msg = "你已经选过该课程，不可重复选择";
        } else if (res == 4) {
            msg = "选课失败，该课程暂未开放选课";
        } else if (res == 5) {
            msg = "选课失败，当前选课系统已关闭";
        } else if (res == 6) {
            String startTime = systemConfigService.getSelectStartTime();
            String endTime = systemConfigService.getSelectEndTime();
            if (startTime != null && !startTime.isEmpty()) {
                msg = "选课失败，当前不在选课时间段内（" + startTime + " 至 " + endTime + "）";
            } else {
                msg = "选课失败，当前不在选课时间段内";
            }
        } else {
            msg = "选课失败";
        }
        if (res == 1) {
            Map<String, Object> map = new HashMap<>();
            map.put("msg", msg);
            return Result.success(map);
        } else {
            return Result.fail(400, msg);
        }
    }

    @GetMapping("/myCourse")
    public Result<Map<String, Object>> myCourse(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> selected = courseService.getSelectedCourseByStudentId(userId);
        boolean canDrop = systemConfigService.isInSelectTimeRange();
        Map<String, Object> map = new HashMap<>();
        map.put("myCourseList", selected);
        map.put("canDrop", canDrop);
        if (!canDrop) {
            map.put("dropHint", "当前不在选课时间段内，无法退选课程");
        }
        return Result.success(map);
    }

    @GetMapping("/dropCourse")
    public Result<Map<String, Object>> dropCourse(Integer courseId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (!systemConfigService.isInSelectTimeRange()) {
            return Result.fail(400, "当前不在选课时间段内，无法退选课程");
        }
        courseService.dropCourse(userId, courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "退课成功");
        return Result.success(map);
    }

    @PostMapping("/doChangePassword")
    public Result<Map<String, Object>> doChangePassword(String oldPassword, String newPassword, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        int res = studentService.changePassword(userId, oldPassword, newPassword);
        if (res == 1) {
            Map<String, Object> map = new HashMap<>();
            map.put("msg", "密码修改成功");
            return Result.success(map);
        } else if (res == 2) {
            return Result.fail(400, "原密码错误");
        } else {
            return Result.fail(400, "修改失败");
        }
    }

    @GetMapping("/announcementList")
    public Result<Map<String, Object>> announcementList(HttpServletRequest request) {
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

    @GetMapping("/courseAnnouncementList")
    public Result<Map<String, Object>> courseAnnouncementList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> myCourses = courseService.getSelectedCourseByStudentId(userId);
        List<Announcement> courseAnnouncements = new ArrayList<>();
        for (Course course : myCourses) {
            List<Announcement> anns = announcementService.findByCourseId(course.getId());
            courseAnnouncements.addAll(anns);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", courseAnnouncements);
        map.put("myCourses", myCourses);
        map.put("tab", "course");
        return Result.success(map);
    }

    @GetMapping("/announcementDetail")
    public Result<Map<String, Object>> announcementDetail(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcement", announcementService.findById(id));
        return Result.success(map);
    }

    @GetMapping("/gradeList")
    public Result<Map<String, Object>> gradeList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Grade> gradeList = gradeService.findByStudentId(userId);
        List<Grade> publishedList = new ArrayList<>();
        for (Grade g : gradeList) {
            if (g.getStatus() != null && g.getStatus() == 1) {
                publishedList.add(g);
            }
        }
        Map<String, Object> gpaInfo = gradeService.calculateGPA(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("gradeList", publishedList);
        map.put("gpaInfo", gpaInfo);
        map.put("allGrades", gradeList);
        return Result.success(map);
    }

    @GetMapping("/gradeHistory")
    public Result<Map<String, Object>> gradeHistory(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Grade> gradeList = gradeService.findByStudentId(userId);
        Map<String, Object> gpaInfo = gradeService.calculateGPA(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("gradeList", gradeList);
        map.put("gpaInfo", gpaInfo);
        return Result.success(map);
    }

    @GetMapping("/exportGrade")
    public void exportGrade(HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
            Student stu = studentService.findById(userId);
            if (stu == null) {
                response.setStatus(404);
                return;
            }
            List<Grade> gradeList = gradeService.findByStudentId(userId);
            List<Grade> publishedList = new ArrayList<>();
            for (Grade g : gradeList) {
                if (g.getStatus() != null && g.getStatus() == 1) {
                    publishedList.add(g);
                }
            }
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition",
                "attachment; filename=我的成绩_" + stu.getName() + ".csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("序号,课程名称,课程编号,教师,平时成绩,期末成绩,综合成绩,状态\n");
            int i = 1;
            for (Grade g : publishedList) {
                response.getWriter().write(String.format("%d,%s,%s,%s,%s,%s,%s,%s\n",
                    i++,
                    g.getCourseName() != null ? g.getCourseName() : "",
                    g.getCourseNo() != null ? g.getCourseNo() : "",
                    g.getTeacherName() != null ? g.getTeacherName() : "",
                    g.getDailyScore() != null ? g.getDailyScore().toString() : "",
                    g.getFinalScore() != null ? g.getFinalScore().toString() : "",
                    g.getTotalScore() != null ? g.getTotalScore().toString() : "",
                    "已发布"));
            }
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/toAppeal")
    public Result<Map<String, Object>> toAppeal(Integer gradeId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Grade grade = gradeService.findById(gradeId);
        Map<String, Object> map = new HashMap<>();
        map.put("grade", grade);
        return Result.success(map);
    }

    @PostMapping("/submitAppeal")
    public Result<Map<String, Object>> submitAppeal(Integer gradeId, String appealReason, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (appealReason != null && !appealReason.trim().isEmpty()) {
            gradeService.submitAppeal(gradeId, appealReason);
            Map<String, Object> map = new HashMap<>();
            map.put("msg", "申诉已提交，请等待教师处理");
            return Result.success(map);
        } else {
            return Result.fail(400, "申诉原因不能为空");
        }
    }

    @GetMapping("/myAttendance")
    public Result<Map<String, Object>> myAttendance(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Attendance> attendanceList = attendanceService.findByStudentId(userId);
        Map<String, Object> stats = attendanceService.getStudentStats(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("attendanceList", attendanceList);
        map.put("stats", stats);
        return Result.success(map);
    }

    @GetMapping("/attendanceStats")
    public Result<Map<String, Object>> attendanceStats(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> stats = attendanceService.getStudentStats(userId);
        List<Attendance> attendanceList = attendanceService.findByStudentId(userId);
        Map<Integer, List<Attendance>> byCourse = new LinkedHashMap<>();
        for (Attendance a : attendanceList) {
            if (a.getCourseId() != null) {
                byCourse.computeIfAbsent(a.getCourseId(), k -> new ArrayList<>()).add(a);
            }
        }
        Map<Integer, Map<String, Object>> courseStats = new LinkedHashMap<>();
        for (Map.Entry<Integer, List<Attendance>> entry : byCourse.entrySet()) {
            int total = entry.getValue().size();
            int absent = (int) entry.getValue().stream().filter(a -> a.getStatus() == 4).count();
            int late = (int) entry.getValue().stream().filter(a -> a.getStatus() == 2).count();
            int normal = (int) entry.getValue().stream().filter(a -> a.getStatus() == 1).count();
            double rate = total > 0 ? Math.round((total - absent) * 100.0 / total * 100.0) / 100.0 : 0;
            Map<String, Object> cs = new HashMap<>();
            cs.put("courseName", entry.getValue().get(0).getCourseName());
            cs.put("total", total);
            cs.put("normal", normal);
            cs.put("late", late);
            cs.put("absent", absent);
            cs.put("rate", rate);
            courseStats.put(entry.getKey(), cs);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("stats", stats);
        map.put("courseStats", courseStats);
        map.put("attendanceList", attendanceList);
        return Result.success(map);
    }

    @GetMapping("/myHomework")
    public Result<Map<String, Object>> myHomework(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> courseList = courseService.getSelectedCourseByStudentId(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseList);
        return Result.success(map);
    }

    @GetMapping("/homeworkByCourse")
    public Result<Map<String, Object>> homeworkByCourse(@RequestParam Integer courseId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(courseId);
        List<Homework> homeworkList = homeworkService.findByCourseId(courseId);
        for (Homework hw : homeworkList) {
            HomeworkSubmission sub = homeworkService.findSubmission(hw.getId(), userId);
            hw.setDescription(sub != null ? (sub.getStatus() == 1 ? "已批改" : "已提交") : "未提交");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        map.put("homeworkList", homeworkList);
        return Result.success(map);
    }

    @GetMapping("/homeworkDetail")
    public Result<Map<String, Object>> homeworkDetail(@RequestParam Integer homeworkId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, userId);
        Map<String, Object> map = new HashMap<>();
        map.put("homework", hw);
        map.put("submission", sub);
        return Result.success(map);
    }

    @GetMapping("/submitHomework")
    public Result<Map<String, Object>> submitHomework(@RequestParam Integer homeworkId, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, userId);
        boolean isOverdue = hw.getDeadline() != null && java.time.LocalDateTime.now().isAfter(hw.getDeadline());
        Map<String, Object> map = new HashMap<>();
        map.put("homework", hw);
        map.put("submission", sub);
        map.put("isOverdue", isOverdue);
        return Result.success(map);
    }

    @PostMapping("/doSubmitHomework")
    public Result<Map<String, Object>> doSubmitHomework(@RequestParam Integer homeworkId,
                                    @RequestParam(required = false) String content,
                                    @RequestParam(required = false) MultipartFile file,
                                    HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Homework hw = homeworkService.findById(homeworkId);
        String fileName = null;
        String filePath = null;
        if (file != null && !file.isEmpty()) {
            try {
                String uploadDir = System.getProperty("user.dir") + "/uploads/submission/";
                java.io.File dir = new java.io.File(uploadDir);
                if (!dir.exists()) dir.mkdirs();
                fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                java.io.File destFile = new java.io.File(uploadDir + fileName);
                file.transferTo(destFile);
                filePath = "/uploads/submission/" + fileName;
                fileName = file.getOriginalFilename();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        HomeworkSubmission exist = homeworkService.findSubmission(homeworkId, userId);
        Map<String, Object> map = new HashMap<>();
        if (exist != null) {
            exist.setContent(content);
            if (fileName != null) {
                exist.setFileName(fileName);
                exist.setFilePath(filePath);
            }
            homeworkService.resubmit(exist);
            map.put("msg", "作业已重新提交");
        } else {
            HomeworkSubmission sub = new HomeworkSubmission();
            sub.setHomeworkId(homeworkId);
            sub.setStudentId(userId);
            sub.setContent(content);
            sub.setFileName(fileName);
            sub.setFilePath(filePath);
            homeworkService.submit(sub);
            map.put("msg", "作业提交成功");
        }
        return Result.success(map);
    }

    @GetMapping("/downloadHomework")
    public void downloadHomework(@RequestParam Integer homeworkId, HttpServletResponse response) {
        try {
            Homework hw = homeworkService.findById(homeworkId);
            if (hw.getAttachmentPath() == null) return;
            java.io.File file = new java.io.File(System.getProperty("user.dir") + hw.getAttachmentPath());
            if (!file.exists()) return;
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + hw.getAttachmentName() + "\"");
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/examScheduleList")
    public Result<Map<String, Object>> examScheduleList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<ExamSchedule> examList = examScheduleService.findByStudentId(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("examList", examList);
        return Result.success(map);
    }

    @GetMapping("/examScheduleByDate")
    public Result<Map<String, Object>> examScheduleByDate(@RequestParam(required = false) String examDate,
                                      HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<ExamSchedule> examList = examScheduleService.findByStudentId(userId);
        if (examDate != null && !examDate.trim().isEmpty()) {
            examList = examList.stream()
                .filter(e -> examDate.equals(e.getExamDate()))
                .collect(java.util.stream.Collectors.toList());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("examList", examList);
        map.put("examDate", examDate);
        return Result.success(map);
    }

    @GetMapping("/mySchedule")
    public Result<Map<String, Object>> mySchedule(
            @RequestParam(required = false) Integer week,
            HttpServletRequest request
    ) {
        // ===================== 1. 从JWT token中获取用户ID =====================
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }

        // ===================== 2. 封装固定时间段映射 =====================
        Map<Integer, String> sectionTimeMap = new HashMap<>();
        sectionTimeMap.put(1, "08:00~08:45");
        sectionTimeMap.put(2, "08:55~09:40");
        sectionTimeMap.put(3, "10:10~10:55");
        sectionTimeMap.put(4, "11:05~11:50");
        sectionTimeMap.put(5, "14:20~15:05");
        sectionTimeMap.put(6, "15:15~16:00");
        sectionTimeMap.put(7, "16:30~17:15");
        sectionTimeMap.put(8, "17:25~18:10");
        sectionTimeMap.put(9, "19:00~19:45");
        sectionTimeMap.put(10, "19:55~20:40");
        sectionTimeMap.put(11, "20:50~21:35");

        // ===================== 3. 调用业务Service查询数据 =====================
        Map<String, Object> gridData = scheduleService.getStudentScheduleGrid(userId, week);
        List<Course> selectedCourses = courseService.getSelectedCourseByStudentId(userId);

        // ===================== 4. 把所有要传给前端的数据打包到一个Map =====================
        Map<String, Object> resultData = new HashMap<>();
        resultData.put("sectionTimeMap", sectionTimeMap);
        resultData.put("scheduleMap", gridData.get("scheduleMap"));
        resultData.put("validWeeks", gridData.get("validWeeks"));
        resultData.put("currentWeek", gridData.get("currentWeek"));
        resultData.put("autoSwitched", gridData.get("autoSwitched"));
        resultData.put("hasSchedules", gridData.get("hasSchedules"));
        resultData.put("weekScheduleCount", gridData.get("weekScheduleCount"));
        resultData.put("maxWeek", 20);
        resultData.put("selectedCourses", selectedCourses);

        // ===================== 5. 返回统一Result格式JSON =====================
        return Result.success(resultData);
    }

}
