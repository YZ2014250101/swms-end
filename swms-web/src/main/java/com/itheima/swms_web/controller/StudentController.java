package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Grade;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Semester;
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

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/student")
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
    public String myInfo(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        model.addAttribute("stu", stu);
        Semester currentSemester = semesterService.findCurrent();
        model.addAttribute("currentSemester", currentSemester);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "student/myInfo";
    }

    @GetMapping("/courseList")
    public String courseList(Model model, HttpSession session){
        List<Course> allCourse = courseService.selectAllCourse();
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        model.addAttribute("courseList",allCourse);
        model.addAttribute("globalSelectable", systemConfigService.getGlobalSelectable());
        model.addAttribute("selectStartTime", systemConfigService.getSelectStartTime());
        model.addAttribute("selectEndTime", systemConfigService.getSelectEndTime());
        model.addAttribute("inSelectTimeRange", systemConfigService.isInSelectTimeRange());
        return "student/courseList";
    }

    @GetMapping("/selectCourse")
    public String selectCourse(Integer courseId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        int res = courseService.selectCourse(stu.getId(), courseId);
        if(res == 1){
            session.setAttribute("msg","选课成功！");
        }else if(res == 2){
            session.setAttribute("msg","选课失败，课程人数已满");
        }else if(res == 3){
            session.setAttribute("msg","你已经选过该课程，不可重复选择");
        }else if(res == 4){
            session.setAttribute("msg","选课失败，该课程暂未开放选课");
        }else if(res == 5){
            session.setAttribute("msg","选课失败，当前选课系统已关闭");
        }else if(res == 6){
            String startTime = systemConfigService.getSelectStartTime();
            String endTime = systemConfigService.getSelectEndTime();
            if(startTime != null && !startTime.isEmpty()){
                session.setAttribute("msg","选课失败，当前不在选课时间段内（" + startTime + " 至 " + endTime + "）");
            }else{
                session.setAttribute("msg","选课失败，当前不在选课时间段内");
            }
        }
        return "redirect:/student/courseList";
    }

    @GetMapping("/myCourse")
    public String myCourse(Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Course> selected = courseService.getSelectedCourseByStudentId(stu.getId());
        model.addAttribute("myCourseList",selected);
        boolean canDrop = systemConfigService.isInSelectTimeRange();
        model.addAttribute("canDrop", canDrop);
        if (!canDrop) {
            model.addAttribute("dropHint", "当前不在选课时间段内，无法退选课程");
        }
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "student/myCourse";
    }

    @GetMapping("/dropCourse")
    public String dropCourse(Integer courseId, HttpSession session){
        if (!systemConfigService.isInSelectTimeRange()) {
            session.setAttribute("msg", "当前不在选课时间段内，无法退选课程");
            return "redirect:/student/myCourse";
        }
        Student stu = (Student) session.getAttribute("loginUser");
        courseService.dropCourse(stu.getId(),courseId);
        return "redirect:/student/myCourse";
    }

    @GetMapping("/changePassword")
    public String changePassword(Model model, HttpSession session){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "student/changePassword";
    }

    @PostMapping("/doChangePassword")
    public String doChangePassword(String oldPassword, String newPassword, HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        int res = studentService.changePassword(stu.getId(), oldPassword, newPassword);
        if(res == 1){
            session.setAttribute("msg","密码修改成功");
            return "redirect:/student/myInfo";
        }else if(res == 2){
            model.addAttribute("msg","原密码错误");
            return "student/changePassword";
        }else{
            model.addAttribute("msg","修改失败");
            return "student/changePassword";
        }
    }

    @GetMapping("/announcementList")
    public String announcementList(Model model){
        List<Announcement> list = announcementService.findPublished();
        model.addAttribute("announcementList", list);
        model.addAttribute("tab", "all");
        return "student/announcementList";
    }

    @GetMapping("/courseAnnouncementList")
    public String courseAnnouncementList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Course> myCourses = courseService.getSelectedCourseByStudentId(stu.getId());
        List<Announcement> courseAnnouncements = new java.util.ArrayList<>();
        for (Course course : myCourses) {
            List<Announcement> anns = announcementService.findByCourseId(course.getId());
            courseAnnouncements.addAll(anns);
        }
        model.addAttribute("announcementList", courseAnnouncements);
        model.addAttribute("myCourses", myCourses);
        model.addAttribute("tab", "course");
        return "student/announcementList";
    }

    @GetMapping("/announcementDetail")
    public String announcementDetail(Integer id, Model model){
        model.addAttribute("announcement", announcementService.findById(id));
        return "student/announcementDetail";
    }

    @GetMapping("/gradeList")
    public String gradeList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
        List<Grade> publishedList = new java.util.ArrayList<>();
        for (Grade g : gradeList) {
            if (g.getStatus() != null && g.getStatus() == 1) {
                publishedList.add(g);
            }
        }
        Map<String, Object> gpaInfo = gradeService.calculateGPA(stu.getId());
        model.addAttribute("gradeList", publishedList);
        model.addAttribute("gpaInfo", gpaInfo);
        model.addAttribute("allGrades", gradeList);
        return "student/gradeList";
    }

    @GetMapping("/gradeHistory")
    public String gradeHistory(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
        Map<String, Object> gpaInfo = gradeService.calculateGPA(stu.getId());
        model.addAttribute("gradeList", gradeList);
        model.addAttribute("gpaInfo", gpaInfo);
        return "student/gradeHistory";
    }

    @GetMapping("/exportGrade")
    public void exportGrade(HttpServletResponse response, HttpSession session) {
        try {
            Student stu = (Student) session.getAttribute("loginUser");
            List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
            List<Grade> publishedList = new java.util.ArrayList<>();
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
    public String toAppeal(Integer gradeId, Model model){
        Grade grade = gradeService.findById(gradeId);
        model.addAttribute("grade", grade);
        return "student/gradeAppeal";
    }

    @PostMapping("/submitAppeal")
    public String submitAppeal(Integer gradeId, String appealReason, HttpSession session){
        if (appealReason != null && !appealReason.trim().isEmpty()) {
            gradeService.submitAppeal(gradeId, appealReason);
            session.setAttribute("msg", "申诉已提交，请等待教师处理");
        } else {
            session.setAttribute("msg", "申诉原因不能为空");
        }
        return "redirect:/student/gradeList";
    }

    @GetMapping("/myAttendance")
    public String myAttendance(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Attendance> attendanceList = attendanceService.findByStudentId(stu.getId());
        Map<String, Object> stats = attendanceService.getStudentStats(stu.getId());
        model.addAttribute("attendanceList", attendanceList);
        model.addAttribute("stats", stats);
        return "student/attendanceList";
    }

    @GetMapping("/attendanceStats")
    public String attendanceStats(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        Map<String, Object> stats = attendanceService.getStudentStats(stu.getId());
        List<Attendance> attendanceList = attendanceService.findByStudentId(stu.getId());
        Map<Integer, List<Attendance>> byCourse = new java.util.LinkedHashMap<>();
        for (Attendance a : attendanceList) {
            if (a.getCourseId() != null) {
                byCourse.computeIfAbsent(a.getCourseId(), k -> new java.util.ArrayList<>()).add(a);
            }
        }
        Map<Integer, Map<String, Object>> courseStats = new java.util.LinkedHashMap<>();
        for (Map.Entry<Integer, List<Attendance>> entry : byCourse.entrySet()) {
            int total = entry.getValue().size();
            int absent = (int) entry.getValue().stream().filter(a -> a.getStatus() == 4).count();
            int late = (int) entry.getValue().stream().filter(a -> a.getStatus() == 2).count();
            int normal = (int) entry.getValue().stream().filter(a -> a.getStatus() == 1).count();
            double rate = total > 0 ? Math.round((total - absent) * 100.0 / total * 100.0) / 100.0 : 0;
            Map<String, Object> cs = new java.util.HashMap<>();
            cs.put("courseName", entry.getValue().get(0).getCourseName());
            cs.put("total", total);
            cs.put("normal", normal);
            cs.put("late", late);
            cs.put("absent", absent);
            cs.put("rate", rate);
            courseStats.put(entry.getKey(), cs);
        }
        model.addAttribute("stats", stats);
        model.addAttribute("courseStats", courseStats);
        model.addAttribute("attendanceList", attendanceList);
        return "student/attendanceStats";
    }

    @GetMapping("/myHomework")
    public String myHomework(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        List<Course> courseList = courseService.getSelectedCourseByStudentId(stu.getId());
        model.addAttribute("courseList", courseList);
        return "student/homeworkList";
    }

    @GetMapping("/homeworkByCourse")
    public String homeworkByCourse(@RequestParam Integer courseId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        Course course = courseService.findById(courseId);
        List<Homework> homeworkList = homeworkService.findByCourseId(courseId);
        for(Homework hw : homeworkList){
            HomeworkSubmission sub = homeworkService.findSubmission(hw.getId(), stu.getId());
            hw.setDescription(sub != null ? (sub.getStatus() == 1 ? "已批改" : "已提交") : "未提交");
        }
        model.addAttribute("course", course);
        model.addAttribute("homeworkList", homeworkList);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg", msg);
            session.removeAttribute("msg");
        }
        return "student/homeworkByCourse";
    }

    @GetMapping("/homeworkDetail")
    public String homeworkDetail(@RequestParam Integer homeworkId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, stu.getId());
        model.addAttribute("homework", hw);
        model.addAttribute("submission", sub);
        return "student/homeworkDetail";
    }

    @GetMapping("/submitHomework")
    public String submitHomework(@RequestParam Integer homeworkId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, stu.getId());
        model.addAttribute("homework", hw);
        model.addAttribute("submission", sub);
        boolean isOverdue = hw.getDeadline() != null && java.time.LocalDateTime.now().isAfter(hw.getDeadline());
        model.addAttribute("isOverdue", isOverdue);
        return "student/submitHomework";
    }

    @PostMapping("/doSubmitHomework")
    public String doSubmitHomework(@RequestParam Integer homeworkId,
                                    @RequestParam(required = false) String content,
                                    @RequestParam(required = false) MultipartFile file,
                                    HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);
        String fileName = null;
        String filePath = null;
        if(file != null && !file.isEmpty()){
            try {
                String uploadDir = System.getProperty("user.dir") + "/uploads/submission/";
                java.io.File dir = new java.io.File(uploadDir);
                if(!dir.exists()) dir.mkdirs();
                fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                java.io.File destFile = new java.io.File(uploadDir + fileName);
                file.transferTo(destFile);
                filePath = "/uploads/submission/" + fileName;
                fileName = file.getOriginalFilename();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        HomeworkSubmission exist = homeworkService.findSubmission(homeworkId, stu.getId());
        if(exist != null){
            exist.setContent(content);
            if(fileName != null){
                exist.setFileName(fileName);
                exist.setFilePath(filePath);
            }
            homeworkService.resubmit(exist);
            session.setAttribute("msg", "作业已重新提交");
        } else {
            HomeworkSubmission sub = new HomeworkSubmission();
            sub.setHomeworkId(homeworkId);
            sub.setStudentId(stu.getId());
            sub.setContent(content);
            sub.setFileName(fileName);
            sub.setFilePath(filePath);
            homeworkService.submit(sub);
            session.setAttribute("msg", "作业提交成功");
        }
        return "redirect:/student/homeworkByCourse?courseId=" + hw.getCourseId();
    }

    @GetMapping("/downloadHomework")
    public void downloadHomework(@RequestParam Integer homeworkId, HttpServletResponse response){
        try {
            Homework hw = homeworkService.findById(homeworkId);
            if(hw.getAttachmentPath() == null) return;
            java.io.File file = new java.io.File(System.getProperty("user.dir") + hw.getAttachmentPath());
            if(!file.exists()) return;
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + hw.getAttachmentName() + "\"");
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/examScheduleList")
    public String examScheduleList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        List<ExamSchedule> examList = examScheduleService.findByStudentId(stu.getId());
        model.addAttribute("examList", examList);
        return "student/examScheduleList";
    }

    @GetMapping("/examScheduleByDate")
    public String examScheduleByDate(@RequestParam(required = false) String examDate,
                                      HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        List<ExamSchedule> examList = examScheduleService.findByStudentId(stu.getId());
        if(examDate != null && !examDate.trim().isEmpty()){
            examList = examList.stream()
                .filter(e -> examDate.equals(e.getExamDate()))
                .collect(java.util.stream.Collectors.toList());
        }
        model.addAttribute("examList", examList);
        model.addAttribute("examDate", examDate);
        return "student/examScheduleList";
    }

    @GetMapping("/mySchedule")
    public String mySchedule(@RequestParam(required = false) Integer week,
                             HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";

        // 构造【节次编号 → 时间段】映射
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

        // 存入Model，传给Thymeleaf页面
        model.addAttribute("sectionTimeMap", sectionTimeMap);
        // 从Service获取课表网格数据
        Map<String, Object> gridData = scheduleService.getStudentScheduleGrid(stu.getId(), week);
        model.addAttribute("scheduleMap", gridData.get("scheduleMap"));
        model.addAttribute("validWeeks", gridData.get("validWeeks"));
        model.addAttribute("currentWeek", gridData.get("currentWeek"));
        model.addAttribute("autoSwitched", gridData.get("autoSwitched"));
        model.addAttribute("hasSchedules", gridData.get("hasSchedules"));
        model.addAttribute("weekScheduleCount", gridData.get("weekScheduleCount"));
        model.addAttribute("maxWeek", 20);

        // 同时获取已选课程列表（无排课时展示）
        List<Course> selectedCourses = courseService.getSelectedCourseByStudentId(stu.getId());
        model.addAttribute("selectedCourses", selectedCourses);

        return "student/schedule";
    }

}
