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

import java.util.List;
import java.util.Map;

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

        // 学生个人信息页（仅学生可访问）
    @GetMapping("/myInfo")
    public String myInfo(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        model.addAttribute("stu", stu);
        // 添加当前学期信息
        Semester currentSemester = semesterService.findCurrent();
        model.addAttribute("currentSemester", currentSemester);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "student/myInfo";
    }


    // 展示【可选课程列表】
    @GetMapping("/courseList")
    public String courseList(Model model, HttpSession session){
        List<Course> allCourse = courseService.selectAllCourse();
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg"); // 使用后清除，防止一直显示
        }        
        model.addAttribute("courseList",allCourse);
        model.addAttribute("globalSelectable", systemConfigService.getGlobalSelectable());
        // 添加选课时间段信息
        model.addAttribute("selectStartTime", systemConfigService.getSelectStartTime());
        model.addAttribute("selectEndTime", systemConfigService.getSelectEndTime());
        model.addAttribute("inSelectTimeRange", systemConfigService.isInSelectTimeRange());
        return "student/courseList";
    }

    // 执行选课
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


    // 我的已选课程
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

    // 退选课程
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

    // 修改密码页面
    @GetMapping("/changePassword")
    public String changePassword(Model model, HttpSession session){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "student/changePassword";
    }

    // 执行修改密码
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

    // ==================== 公告查看接口 ====================

    /**
     * 查看全校公告列表
     */
    @GetMapping("/announcementList")
    public String announcementList(Model model){
        // 查询已发布且范围为全校或学生的公告
        List<Announcement> list = announcementService.findPublished();
        // 过滤出全校公告(scope=0)和仅学生可见(scope=1)的公告
        model.addAttribute("announcementList", list);
        model.addAttribute("tab", "all");
        return "student/announcementList";
    }

    /**
     * 查看课程公告列表
     */
    @GetMapping("/courseAnnouncementList")
    public String courseAnnouncementList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        // 获取学生已选课程
        List<Course> myCourses = courseService.getSelectedCourseByStudentId(stu.getId());
        // 查询每门课程的公告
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

    /**
     * 查看公告详情
     */
    @GetMapping("/announcementDetail")
    public String announcementDetail(Integer id, Model model){
        model.addAttribute("announcement", announcementService.findById(id));
        return "student/announcementDetail";
    }

    // ==================== 成绩管理接口 ====================

    /**
     * 我的成绩列表（含GPA统计）
     */
    @GetMapping("/gradeList")
    public String gradeList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        // 查询学生所有成绩
        List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
        // 过滤出已发布的成绩供查看
        List<Grade> publishedList = new java.util.ArrayList<>();
        for (Grade g : gradeList) {
            if (g.getStatus() != null && g.getStatus() == 1) {
                publishedList.add(g);
            }
        }
        // 计算GPA
        Map<String, Object> gpaInfo = gradeService.calculateGPA(stu.getId());
        
        model.addAttribute("gradeList", publishedList);
        model.addAttribute("gpaInfo", gpaInfo);
        model.addAttribute("allGrades", gradeList);
        return "student/gradeList";
    }

    /**
     * 历史成绩查看（所有状态的成绩）
     */
    @GetMapping("/gradeHistory")
    public String gradeHistory(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
        Map<String, Object> gpaInfo = gradeService.calculateGPA(stu.getId());
        model.addAttribute("gradeList", gradeList);
        model.addAttribute("gpaInfo", gpaInfo);
        return "student/gradeHistory";
    }

    /**
     * 导出成绩为CSV
     */
    @GetMapping("/exportGrade")
    public void exportGrade(HttpServletResponse response, HttpSession session) {
        try {
            Student stu = (Student) session.getAttribute("loginUser");
            List<Grade> gradeList = gradeService.findByStudentId(stu.getId());
            // 只导出已发布的成绩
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

    /**
     * 跳转到成绩申诉页面
     */
    @GetMapping("/toAppeal")
    public String toAppeal(Integer gradeId, Model model){
        Grade grade = gradeService.findById(gradeId);
        model.addAttribute("grade", grade);
        return "student/gradeAppeal";
    }

    /**
     * 提交成绩申诉
     */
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

    // ==================== 考勤管理接口（学生端） ====================

    /**
     * 学生个人考勤记录页面
     */
    @GetMapping("/myAttendance")
    public String myAttendance(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        List<Attendance> attendanceList = attendanceService.findByStudentId(stu.getId());
        Map<String, Object> stats = attendanceService.getStudentStats(stu.getId());
        
        model.addAttribute("attendanceList", attendanceList);
        model.addAttribute("stats", stats);
        return "student/attendanceList";
    }

    /**
     * 学生考勤统计页面
     */
    @GetMapping("/attendanceStats")
    public String attendanceStats(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        Map<String, Object> stats = attendanceService.getStudentStats(stu.getId());
        List<Attendance> attendanceList = attendanceService.findByStudentId(stu.getId());
        
        // 按课程分组统计
        Map<Integer, List<Attendance>> byCourse = new java.util.LinkedHashMap<>();
        for (Attendance a : attendanceList) {
            if (a.getCourseId() != null) {
                byCourse.computeIfAbsent(a.getCourseId(), k -> new java.util.ArrayList<>()).add(a);
            }
        }
        // 计算每门课的出勤率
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

    // ==================== 作业管理接口（学生端） ====================

    /**
     * 我的作业列表（先选课程）
     */
    @GetMapping("/myHomework")
    public String myHomework(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        // 查询学生已选课程
        List<Course> courseList = courseService.getSelectedCourseByStudentId(stu.getId());
        model.addAttribute("courseList", courseList);
        return "student/homeworkList";
    }

    /**
     * 某课程的作业列表（学生视角）
     */
    @GetMapping("/homeworkByCourse")
    public String homeworkByCourse(@RequestParam Integer courseId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        Course course = courseService.findById(courseId);
        List<Homework> homeworkList = homeworkService.findByCourseId(courseId);
        // 为每个作业查询学生的提交状态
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

    /**
     * 查看作业详情
     */
    @GetMapping("/homeworkDetail")
    public String homeworkDetail(@RequestParam Integer homeworkId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, stu.getId());
        model.addAttribute("homework", hw);
        model.addAttribute("submission", sub);
        return "student/homeworkDetail";
    }

    /**
     * 提交作业页面
     */
    @GetMapping("/submitHomework")
    public String submitHomework(@RequestParam Integer homeworkId, Model model, HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);
        HomeworkSubmission sub = homeworkService.findSubmission(homeworkId, stu.getId());
        model.addAttribute("homework", hw);
        model.addAttribute("submission", sub);
        // 判断是否已过截止时间（补交）
        boolean isOverdue = hw.getDeadline() != null && java.time.LocalDateTime.now().isAfter(hw.getDeadline());
        model.addAttribute("isOverdue", isOverdue);
        return "student/submitHomework";
    }

    /**
     * 保存作业提交
     */
    @PostMapping("/doSubmitHomework")
    public String doSubmitHomework(@RequestParam Integer homeworkId,
                                    @RequestParam(required = false) String content,
                                    @RequestParam(required = false) MultipartFile file,
                                    HttpSession session){
        Student stu = (Student) session.getAttribute("loginUser");
        Homework hw = homeworkService.findById(homeworkId);

        // 处理文件上传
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

        // 检查是否已提交过
        HomeworkSubmission exist = homeworkService.findSubmission(homeworkId, stu.getId());
        if(exist != null){
            // 补交/重新提交
            exist.setContent(content);
            if(fileName != null){
                exist.setFileName(fileName);
                exist.setFilePath(filePath);
            }
            homeworkService.resubmit(exist);
            session.setAttribute("msg", "作业已重新提交");
        } else {
            // 首次提交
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

    /**
     * 下载作业附件
     */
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

    // ==================== 考试管理接口（学生端） ====================

    /**
     * 我的考试安排列表
     */
    @GetMapping("/examScheduleList")
    public String examScheduleList(HttpSession session, Model model){
        Student stu = (Student) session.getAttribute("loginUser");
        if(stu == null) return "redirect:/student/login";
        List<ExamSchedule> examList = examScheduleService.findByStudentId(stu.getId());
        model.addAttribute("examList", examList);
        return "student/examScheduleList";
    }

    /**
     * 按日期筛选考试安排
     */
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

}