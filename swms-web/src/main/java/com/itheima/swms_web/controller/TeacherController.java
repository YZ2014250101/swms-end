package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.entity.Semester;
import com.itheima.swms_web.entity.Announcement;
import com.itheima.swms_web.entity.Grade;
import com.itheima.swms_web.entity.Attendance;
import com.itheima.swms_web.entity.StudentCourse;
import com.itheima.swms_web.entity.Homework;
import com.itheima.swms_web.entity.HomeworkSubmission;

import com.itheima.swms_web.mapper.StudentCourseMapper;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.SemesterService;
import com.itheima.swms_web.service.AnnouncementService;
import com.itheima.swms_web.service.AnnouncementCategoryService;
import com.itheima.swms_web.service.GradeService;
import com.itheima.swms_web.service.AttendanceService;
import com.itheima.swms_web.service.HomeworkService;


import java.util.List;
import java.util.Map;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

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
@RequestMapping("/teacher")
public class TeacherController {
    @Resource
    private TeacherService teacherService;
    @Resource
    private StudentService studentService;
    @Resource
    private CourseService courseService;
    @Resource
    private SemesterService semesterService;
    @Resource
    private AnnouncementService announcementService;
    @Resource
    private AnnouncementCategoryService announcementCategoryService;
    @Resource
    private GradeService gradeService;
    @Resource
    private AttendanceService attendanceService;
    @Resource
    private StudentCourseMapper studentCourseMapper;
    @Resource
    private HomeworkService homeworkService;


        // 教师个人信息页（仅教师可访问）
    @GetMapping("/myInfo")
    public String myInfo(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        model.addAttribute("teacher", teacher);
        // 添加当前学期信息
        Semester currentSemester = semesterService.findCurrent();
        model.addAttribute("currentSemester", currentSemester);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "teacher/myInfo";
    }



    
    // 跳转新增页面
    @GetMapping("/toAdd")
    public String toAdd(HttpSession session, Model model){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg"); // 使用后清除，防止一直显示
        }
        return "teacher/addStudent";
    }

    // 新增学生
    @PostMapping("/addStudent")
    public String add(Student student, HttpSession session){
        // 根据学号查询学生，判断是否存在
        Student existStu = studentService.getByStudentId(student.getStudentId());
        if(existStu != null){
            // 学号重复，存入提示信息
            session.setAttribute("msg","该学号学生已存在！");
            // 重定向回到新增页面
            return "redirect:/teacher/toAdd";
        }
        // 不存在则新增
        studentService.add(student);
        return "redirect:/teacher/studentList";
    }

    // 跳转编辑页面（回显数据）
    @GetMapping("/toEdit")
    public String toEdit(Integer id, Model model){
        Student stu = studentService.findById(id);
        model.addAttribute("stu", stu);
        return "teacher/editStudent";
    }

    // 提交编辑更新
    @PostMapping("/update")
    public String update(Student student){
        studentService.update(student);
        return "redirect:/teacher/studentList";
    }

    // 删除学生
    @GetMapping("/deleteStudent")
    public String delete(@RequestParam Integer studentId,@RequestParam Integer courseId){
        teacherService.deleteStudent(studentId,courseId);
        courseService.decSelectedNum(courseId);
        return "redirect:/teacher/studentList?courseId="+courseId;
    }


    /**
     * 1. 所授课程列表（学期授课清单 / 教师个人课表页面，共用页面）
     * 同时传递当前学期信息，供页面显示成绩录入时间
     */
    @GetMapping("/myCourse")
    public String myCourse(Model model, HttpSession session){
        // key 和登录处保持一致：loginUser
        Teacher loginTeacher = (Teacher) session.getAttribute("loginUser");
        // 增加判空，防止直接访问报错
        if(loginTeacher == null){
            return "redirect:/teacher/login";
        }
        Integer teacherId = loginTeacher.getId();
        List<Course> courseList = teacherService.getMyCourseList(teacherId);
        model.addAttribute("courseList", courseList);
        
        // 添加当前学期信息（包含成绩录入时间）
        Semester currentSemester = semesterService.findCurrent();
        model.addAttribute("currentSemester", currentSemester);
        
        return "teacher/myCourse";
    }

    /**
     * 2. 根据课程id 查询选课学生名单
     */
    @GetMapping("/studentList")
    public String studentList(@RequestParam Integer courseId, Model model, HttpSession session){
        Teacher loginTeacher = (Teacher) session.getAttribute("loginUser");
        if(loginTeacher == null){
            return "redirect:/teacher/login";
        }
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        model.addAttribute("studentList", studentList);
        model.addAttribute("courseId", courseId);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg", msg);
            session.removeAttribute("msg");
        }
        String msgType = (String) session.getAttribute("msgType");
        if(msgType != null){
            model.addAttribute("msgType", msgType);
            session.removeAttribute("msgType");
        }
        return "teacher/studentList";
    }

    /**
     * 将学生添加到课程（教师端手动添加选课学生）
     * 根据学号查找已有学生，若不存在则提示错误
     */
    @PostMapping("/addStudentToCourse")
    public String addStudentToCourse(@RequestParam Integer courseId,
                                      @RequestParam String studentNo,
                                      HttpSession session){
        // 1. 根据学号查找学生
        Student student = studentService.getByStudentId(studentNo);
        if (student == null) {
            session.setAttribute("msg", "您输入的信息有误或学生不存在");
            session.setAttribute("msgType", "error");
            return "redirect:/teacher/studentList?courseId=" + courseId;
        }

        // 2. 检查是否已经选了该课程
        StudentCourse exist = studentCourseMapper.findByStuAndCourse(student.getId(), courseId);
        if (exist != null) {
            session.setAttribute("msg", "该学生已经在本课程名单中");
            session.setAttribute("msgType", "error");
            return "redirect:/teacher/studentList?courseId=" + courseId;
        }

        // 3. 插入选课记录
        StudentCourse sc = new StudentCourse();
        sc.setStudentId(student.getId());
        sc.setCourseId(courseId);
        studentCourseMapper.insert(sc);

        // 4. 课程选课人数+1
        courseService.incSelectedNum(courseId);

        session.setAttribute("msg", "学生 " + student.getName() + " 添加成功");
        session.setAttribute("msgType", "success");
        return "redirect:/teacher/studentList?courseId=" + courseId;
    }

    // 修改密码页面
    @GetMapping("/changePassword")
    public String changePassword(Model model, HttpSession session){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "teacher/changePassword";
    }

    // 执行修改密码
    @PostMapping("/doChangePassword")
    public String doChangePassword(String oldPassword, String newPassword, HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        int res = teacherService.changePassword(teacher.getId(), oldPassword, newPassword);
        if(res == 1){
            session.setAttribute("msg","密码修改成功");
            return "redirect:/teacher/myInfo";
        }else if(res == 2){
            model.addAttribute("msg","原密码错误");
            return "teacher/changePassword";
        }else{
            model.addAttribute("msg","修改失败");
            return "teacher/changePassword";
        }
    }

    // ==================== 课程公告管理接口 ====================

    /**
     * 教师发布的公告列表
     */
    @GetMapping("/myAnnouncementList")
    public String myAnnouncementList(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 查询该教师发布的所有公告
        model.addAttribute("announcementList", 
            announcementService.findByPublisher(teacher.getId(), "teacher"));
        return "teacher/myAnnouncementList";
    }

    /**
     * 跳转新增课程公告页面
     */
    @GetMapping("/toAddAnnouncement")
    public String toAddAnnouncement(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 查询该教师授课的所有课程
        List<Course> myCourses = teacherService.getMyCourseList(teacher.getId());
        model.addAttribute("myCourses", myCourses);
        model.addAttribute("categoryList", announcementCategoryService.findActive());
        return "teacher/addAnnouncement";
    }

    /**
     * 提交新增课程公告
     */
    @PostMapping("/addAnnouncement")
    public String addAnnouncement(Announcement announcement, HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        announcement.setPublisherId(teacher.getId());
        announcement.setPublisherRole("teacher");
        // 教师发布的公告需要审核，状态设置为待审核
        announcement.setStatus(0);
        announcement.setIsTop(0);
        announcementService.add(announcement);
        return "redirect:/teacher/myAnnouncementList";
    }

    /**
     * 跳转编辑公告页面
     */
    @GetMapping("/toEditAnnouncement")
    public String toEditAnnouncement(Integer id, HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        model.addAttribute("announcement", announcementService.findById(id));
        model.addAttribute("categoryList", announcementCategoryService.findActive());
        // 查询该教师授课的所有课程
        List<Course> myCourses = teacherService.getMyCourseList(teacher.getId());
        model.addAttribute("myCourses", myCourses);
        return "teacher/editAnnouncement";
    }

    /**
     * 提交编辑公告
     */
    @PostMapping("/updateAnnouncement")
    public String updateAnnouncement(Announcement announcement, HttpSession session){
        // 教师修改公告后重置为待审核状态
        announcement.setStatus(0);
        announcement.setIsTop(0);
        announcementService.update(announcement);
        return "redirect:/teacher/myAnnouncementList";
    }

    /**
     * 删除公告
     */
    @GetMapping("/deleteAnnouncement")
    public String deleteAnnouncement(Integer id){
        announcementService.delete(id);
        return "redirect:/teacher/myAnnouncementList";
    }

    /**
     * 查看公告详情
     */
    @GetMapping("/announcementDetail")
    public String announcementDetail(Integer id, Model model){
        model.addAttribute("announcement", announcementService.findById(id));
        return "teacher/announcementDetail";
    }

    // ==================== 选课学生管理接口 ====================

    /**
     * 选课学生名单列表
     */
    @GetMapping("/studentListForGrade")
    public String studentListForGrade(Integer courseId, Model model){
        // 获取该课程的选课学生列表
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        Course course = courseService.findById(courseId);
        model.addAttribute("studentList", studentList);
        model.addAttribute("course", course);
        // 检查成绩录入时间
        model.addAttribute("currentSemester", semesterService.findCurrent());
        return "teacher/studentListForGrade";
    }

    /**
     * 导出选课学生名单（CSV）
     */
    @GetMapping("/exportStudentList")
    public void exportStudentList(Integer courseId, HttpServletResponse response) {
        try {
            List<Student> studentList = teacherService.getStudentListByCourse(courseId);
            Course course = courseService.findById(courseId);
            
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", 
                "attachment; filename=学生名单_" + course.getCourseName() + ".csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("序号,学号,姓名,专业\n");
            int i = 1;
            for (Student s : studentList) {
                response.getWriter().write(String.format("%d,%s,%s,%s\n",
                    i++, s.getStudentId(), s.getName(), s.getMajor()));
            }
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 成绩管理接口 ====================

    /**
     * 成绩录入页面（显示该课程的所有学生，可录入成绩）
     * 受管理员按学期设置的成绩录入开关控制：
     *   - 管理员未开启任何学期的成绩录入时，教师无法录入
     *   - 开启某学期后，教师只能录入课程编号（YY{1|2}XXX）匹配该学期的课程成绩
     */
    @GetMapping("/gradeInput")
    public String gradeInput(Integer courseId, HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 获取该教师该课程的所有学生成绩记录
        List<Grade> gradeList = gradeService.findByCourseAndTeacher(courseId, teacher.getId());
        // 获取该课程的选课学生列表
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        Course course = courseService.findById(courseId);

        // 检查成绩录入开关：管理员是否已开启某学期的成绩录入
        Semester gradeInputSemester = semesterService.findGradeInputSemester();
        boolean gradeInputAllowed = false;
        String gradeInputMsg = null;
        if (gradeInputSemester == null) {
            gradeInputMsg = "管理员尚未开启成绩录入功能，请联系管理员开启对应学期的成绩录入。";
        } else if (course == null || course.getCourseNo() == null) {
            gradeInputMsg = "课程信息异常，无法录入成绩。";
        } else if (!courseMatchesSemester(course.getCourseNo(), gradeInputSemester)) {
            gradeInputMsg = "当前成绩录入已开启的学期为：" + gradeInputSemester.getAcademicYear() + " "
                    + gradeInputSemester.getSemesterName() + "，该课程不属于此学期，无法录入成绩。";
        } else {
            gradeInputAllowed = true;
        }

        model.addAttribute("gradeList", gradeList);
        model.addAttribute("studentList", studentList);
        model.addAttribute("course", course);
        model.addAttribute("currentSemester", semesterService.findCurrent());
        model.addAttribute("gradeInputAllowed", gradeInputAllowed);
        model.addAttribute("gradeInputMsg", gradeInputMsg);
        return "teacher/gradeInput";
    }

    /**
     * 判断课程编号是否属于指定学期
     * 课程编号格式：YY{1|2}XXX（如251001）
     *   - 前两位为年份代码（如25对应2025年）
     *   - 第三位为学期代码（1第一学期，2第二学期）
     * 学期的academicYear格式如"2025-2026"，取起始年份后两位；
     * semesterName含"一"视为第一学期，含"二"视为第二学期。
     * @param courseNo 课程编号
     * @param semester 学期对象
     * @return true属于该学期 false不属于
     */
    private boolean courseMatchesSemester(String courseNo, Semester semester) {
        if (courseNo == null || courseNo.length() < 3 || semester == null) {
            return false;
        }
        // 课程编号前两位为年份代码
        String courseYearCode = courseNo.substring(0, 2);
        // 课程编号第三位为学期代码
        String courseSemesterCode = courseNo.substring(2, 3);

        // 从学期的academicYear提取年份代码（如"2025-2026"→"25"）
        String academicYear = semester.getAcademicYear();
        if (academicYear == null || academicYear.length() < 4) {
            return false;
        }
        String semesterYearCode = academicYear.substring(2, 4);

        // 从学期的semesterName推断学期代码
        String semesterName = semester.getSemesterName();
        String semesterCode;
        if (semesterName != null && semesterName.contains("一")) {
            semesterCode = "1";
        } else if (semesterName != null && semesterName.contains("二")) {
            semesterCode = "2";
        } else {
            return false;
        }

        return courseYearCode.equals(semesterYearCode) && courseSemesterCode.equals(semesterCode);
    }

    /**
     * 判断指定课程是否允许成绩录入
     * 需同时满足：管理员已开启某学期的成绩录入开关 且 该课程编号属于该学期
     * @param courseId 课程主键ID
     * @return true允许 false不允许
     */
    private boolean isGradeInputAllowedForCourse(Integer courseId) {
        if (courseId == null) {
            return false;
        }
        Semester semester = semesterService.findGradeInputSemester();
        if (semester == null) {
            return false;
        }
        Course course = courseService.findById(courseId);
        if (course == null || course.getCourseNo() == null) {
            return false;
        }
        return courseMatchesSemester(course.getCourseNo(), semester);
    }

    /**
     * 保存单个学生成绩
     * 受成绩录入开关控制：未开启或课程不属于已开启学期时拒绝保存
     */
    @PostMapping("/saveGrade")
    public String saveGrade(Grade grade, HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 成绩录入开关校验：未开启或课程不属于已开启学期时拒绝保存
        if (!isGradeInputAllowedForCourse(grade.getCourseId())) {
            return "redirect:/teacher/gradeInput?courseId=" + grade.getCourseId();
        }
        grade.setTeacherId(teacher.getId());
        Grade existing = gradeService.findByStudentAndCourse(grade.getStudentId(), grade.getCourseId());
        if (existing != null) {
            // 已存在则更新
            grade.setId(existing.getId());
            gradeService.update(grade);
        } else {
            // 不存在则新增
            gradeService.add(grade);
        }
        return "redirect:/teacher/gradeInput?courseId=" + grade.getCourseId();
    }

    /**
     * 批量保存成绩
     * 受成绩录入开关控制：未开启或课程不属于已开启学期时拒绝保存
     */
    @PostMapping("/batchSaveGrade")
    public String batchSaveGrade(@RequestParam("studentIds") List<Integer> studentIds,
                                 @RequestParam("courseId") Integer courseId,
                                 @RequestParam(value = "dailyScores", required = false) List<Double> dailyScores,
                                 @RequestParam(value = "finalScores", required = false) List<Double> finalScores,
                                 HttpSession session){
        // 成绩录入开关校验
        if (!isGradeInputAllowedForCourse(courseId)) {
            return "redirect:/teacher/gradeInput?courseId=" + courseId;
        }
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 遍历保存每个学生的成绩
        for (int i = 0; i < studentIds.size(); i++) {
            Grade grade = new Grade();
            grade.setStudentId(studentIds.get(i));
            grade.setCourseId(courseId);
            grade.setTeacherId(teacher.getId());
            grade.setDailyScore(dailyScores != null && i < dailyScores.size() ? dailyScores.get(i) : null);
            grade.setFinalScore(finalScores != null && i < finalScores.size() ? finalScores.get(i) : null);
            
            Grade existing = gradeService.findByStudentAndCourse(grade.getStudentId(), courseId);
            if (existing != null) {
                grade.setId(existing.getId());
                gradeService.update(grade);
            } else {
                gradeService.add(grade);
            }
        }
        return "redirect:/teacher/gradeInput?courseId=" + courseId;
    }

    /**
     * 发布成绩（审核通过）
     */
    @GetMapping("/publishGrade")
    public String publishGrade(Integer id){
        gradeService.publish(id);
        Grade grade = gradeService.findById(id);
        return "redirect:/teacher/gradeInput?courseId=" + grade.getCourseId();
    }

    /**
     * 批量发布成绩
     */
    @PostMapping("/batchPublishGrade")
    public String batchPublishGrade(@RequestParam("ids") List<Integer> ids, 
                                     @RequestParam(value = "courseId", required = false) Integer courseId){
        gradeService.publishBatch(ids);
        if (courseId != null) {
            return "redirect:/teacher/gradeInput?courseId=" + courseId;
        }
        return "redirect:/teacher/gradeReviewList";
    }

    /**
     * 删除成绩
     */
    @GetMapping("/deleteGrade")
    public String deleteGrade(Integer id){
        Grade grade = gradeService.findById(id);
        Integer courseId = grade != null ? grade.getCourseId() : null;
        gradeService.delete(id);
        return "redirect:/teacher/gradeInput?courseId=" + courseId;
    }

    // ==================== 成绩导入导出接口 ====================

    /**
     * 导出成绩为CSV
     */
    @GetMapping("/exportGrade")
    public void exportGrade(Integer courseId, HttpServletResponse response, HttpSession session) {
        try {
            Teacher teacher = (Teacher) session.getAttribute("loginUser");
            List<Grade> gradeList = gradeService.findByCourseAndTeacher(courseId, teacher.getId());
            Course course = courseService.findById(courseId);
            
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", 
                "attachment; filename=成绩_" + course.getCourseName() + ".csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("序号,学号,姓名,平时成绩,期末成绩,综合成绩,状态\n");
            int i = 1;
            for (Grade g : gradeList) {
                String status = "";
                if (g.getStatus() != null) {
                    switch (g.getStatus()) {
                        case 0: status = "待审核"; break;
                        case 1: status = "已发布"; break;
                        case 2: status = "已驳回"; break;
                    }
                }
                response.getWriter().write(String.format("%d,%s,%s,%s,%s,%s,%s\n",
                    i++,
                    g.getStudentNo() != null ? g.getStudentNo() : "",
                    g.getStudentName() != null ? g.getStudentName() : "",
                    g.getDailyScore() != null ? g.getDailyScore().toString() : "",
                    g.getFinalScore() != null ? g.getFinalScore().toString() : "",
                    g.getTotalScore() != null ? g.getTotalScore().toString() : "",
                    status));
            }
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 跳转到成绩导入页面
     */
    @GetMapping("/toImportGrade")
    public String toImportGrade(Integer courseId, Model model){
        Course course = courseService.findById(courseId);
        model.addAttribute("course", course);
        return "teacher/importGrade";
    }

    /**
     * 下载成绩导入模板
     */
    @GetMapping("/downloadGradeTemplate")
    public void downloadGradeTemplate(HttpServletResponse response) {
        try {
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=成绩导入模板.csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("学号,平时成绩,期末成绩\n");
            response.getWriter().write("2024001,85,90\n");
            response.getWriter().write("2024002,78,85\n");
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 处理成绩批量导入
     */
    @PostMapping("/importGrade")
    public String importGrade(@RequestParam("file") MultipartFile file,
                              @RequestParam("courseId") Integer courseId,
                              HttpSession session) {
        try {
            Teacher teacher = (Teacher) session.getAttribute("loginUser");
            List<Student> studentList = teacherService.getStudentListByCourse(courseId);
            List<Grade> gradeList = new ArrayList<>();
            
            // 跳过BOM和标题行
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
            String line = reader.readLine(); // skip header
            if (line != null && line.startsWith("\ufeff")) {
                line = line.substring(1);
            }
            
            int successCount = 0;
            int failCount = 0;
            
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                
                String studentNo = parts[0].trim();
                Double dailyScore = null;
                Double finalScore = null;
                try {
                    dailyScore = Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException e) {
                    // 平时成绩为空或格式错误
                }
                try {
                    finalScore = Double.parseDouble(parts[2].trim());
                } catch (NumberFormatException e) {
                    // 期末成绩为空或格式错误
                }
                
                // 查找学号对应的学生
                Student student = null;
                for (Student s : studentList) {
                    if (studentNo.equals(s.getStudentId())) {
                        student = s;
                        break;
                    }
                }
                
                if (student != null) {
                    Grade grade = new Grade();
                    grade.setStudentId(student.getId());
                    grade.setCourseId(courseId);
                    grade.setTeacherId(teacher.getId());
                    grade.setDailyScore(dailyScore);
                    grade.setFinalScore(finalScore);
                    grade.setStudentName(student.getName());
                    grade.setStudentNo(student.getStudentId());
                    gradeList.add(grade);
                    successCount++;
                } else {
                    failCount++;
                }
            }
            reader.close();
            
            if (!gradeList.isEmpty()) {
                gradeService.batchImport(gradeList);
                session.setAttribute("msg", "导入成功" + successCount + "条，失败" + failCount + "条");
            } else {
                session.setAttribute("msg", "导入失败，没有有效的学生数据");
            }
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("msg", "导入失败：" + e.getMessage());
        }
        return "redirect:/teacher/gradeInput?courseId=" + courseId;
    }

    // ==================== 成绩审核和申诉接口 ====================

    /**
     * 成绩审核页面
     */
    @GetMapping("/gradeReviewList")
    public String gradeReviewList(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        // 查询该教师待审核的成绩
        List<Grade> allGrades = gradeService.findByTeacherId(teacher.getId());
        List<Grade> pendingList = new java.util.ArrayList<>();
        for (Grade g : allGrades) {
            if (g.getStatus() != null && g.getStatus() == 0) {
                pendingList.add(g);
            }
        }
        model.addAttribute("gradeList", pendingList);
        return "teacher/gradeReviewList";
    }

    /**
     * 申诉处理页面
     */
    @GetMapping("/appealList")
    public String appealList(Model model){
        model.addAttribute("gradeList", gradeService.findAppealPending());
        return "teacher/appealList";
    }

    /**
     * 处理申诉
     */
    @PostMapping("/handleAppeal")
    public String handleAppeal(Integer id, Integer appealStatus, String appealReason){
        gradeService.handleAppeal(id, appealStatus, appealReason);
        return "redirect:/teacher/appealList";
    }

    /**
     * 驳回成绩
     */
    @GetMapping("/rejectGrade")
    public String rejectGrade(Integer id, String rejectReason, HttpSession session){
        Grade grade = gradeService.findById(id);
        Integer courseId = grade != null ? grade.getCourseId() : null;
        gradeService.reject(id, rejectReason);
        session.setAttribute("msg", "成绩已驳回");
        if (courseId != null) {
            return "redirect:/teacher/gradeReviewList";
        }
        return "redirect:/teacher/gradeManagement";
    }

    // ==================== 成绩统计分析接口 ====================

    /**
     * 成绩统计页面
     */
    @GetMapping("/gradeStats")
    public String gradeStats(Integer courseId, Model model){
        Course course = courseService.findById(courseId);
        Map<String, Object> stats = gradeService.getCourseStats(courseId);
        model.addAttribute("course", course);
        model.addAttribute("stats", stats);
        return "teacher/gradeStats";
    }

    /**
     * 成绩管理主页（选择课程）
     */
    @GetMapping("/gradeManagement")
    public String gradeManagement(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        List<Course> courseList = teacherService.getMyCourseList(teacher.getId());
        model.addAttribute("courseList", courseList);
        return "teacher/gradeManagement";
    }

    // ==================== 考勤管理接口 ====================

    /**
     * 考勤管理主页（选择课程）
     */
    @GetMapping("/attendanceManagement")
    public String attendanceManagement(HttpSession session, Model model){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        List<Course> courseList = teacherService.getMyCourseList(teacher.getId());
        model.addAttribute("courseList", courseList);
        return "teacher/attendanceManagement";
    }

    /**
     * 课堂考勤页面（选择日期进行考勤登记）
     */
    @GetMapping("/attendanceCheck")
    public String attendanceCheck(Integer courseId, HttpSession session, Model model){
        Course course = courseService.findById(courseId);
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        List<Attendance> todayList = attendanceService.findByCourseAndDate(courseId, 
            java.time.LocalDate.now().toString());
        Map<String, Object> stats = attendanceService.getCourseStats(courseId);
        model.addAttribute("hours", course.getHours());
        model.addAttribute("course", course);
        model.addAttribute("studentList", studentList);
        model.addAttribute("todayList", todayList);
        model.addAttribute("stats", stats);
        model.addAttribute("todayDate", java.time.LocalDate.now().toString());
        return "teacher/attendanceCheck";
    }

    /**
     * 保存单条考勤记录
     */
    @PostMapping("/saveAttendance")
    public String saveAttendance(Attendance attendance, HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        attendance.setTeacherId(teacher.getId());
        if (attendance.getId() != null) {
            attendanceService.update(attendance);
        } else {
            attendanceService.add(attendance);
        }
        return "redirect:/teacher/attendanceCheck?courseId=" + attendance.getCourseId();
    }

    /**
     * 批量保存考勤
     */
    @PostMapping("/batchSaveAttendance")
    public String batchSaveAttendance(@RequestParam("studentIds") List<Integer> studentIds,
                                       @RequestParam("courseId") Integer courseId,
                                       @RequestParam("attendanceDate") String attendanceDate,
                                       @RequestParam(value = "statuses", required = false) List<Integer> statuses,
                                       HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        List<Attendance> list = new java.util.ArrayList<>();
        for (int i = 0; i < studentIds.size(); i++) {
            Attendance att = new Attendance();
            att.setStudentId(studentIds.get(i));
            att.setCourseId(courseId);
            att.setTeacherId(teacher.getId());
            att.setAttendanceDate(java.time.LocalDate.parse(attendanceDate));
            att.setTimeSection("第1-2节");
            att.setStatus(statuses != null && i < statuses.size() ? statuses.get(i) : 1);
            list.add(att);
        }
        attendanceService.batchAdd(list);
        return "redirect:/teacher/attendanceCheck?courseId=" + courseId + "&attendanceDate=" + attendanceDate;
    }

    /**
     * 修改考勤记录
     */
    @GetMapping("/editAttendance")
    public String editAttendance(Integer id, Model model){
        model.addAttribute("attendance", attendanceService.findById(id));
        return "teacher/editAttendance";
    }

    /**
     * 提交修改
     */
    @PostMapping("/updateAttendance")
    public String updateAttendance(Attendance attendance){
        Attendance existing = attendanceService.findById(attendance.getId());
        Integer courseId = existing != null ? existing.getCourseId() : null;
        attendanceService.update(attendance);
        if (courseId != null) {
            return "redirect:/teacher/attendanceCheck?courseId=" + courseId;
        }
        return "redirect:/teacher/attendanceManagement";
    }

    /**
     * 删除考勤记录
     */
    @GetMapping("/deleteAttendance")
    public String deleteAttendance(Integer id){
        Attendance att = attendanceService.findById(id);
        Integer courseId = att != null ? att.getCourseId() : null;
        attendanceService.delete(id);
        if (courseId != null) {
            return "redirect:/teacher/attendanceCheck?courseId=" + courseId;
        }
        return "redirect:/teacher/attendanceManagement";
    }

    /**
     * 考勤报表页面（班级考勤统计）
     */
    @GetMapping("/attendanceStats")
    public String attendanceStats(Integer courseId, Model model){
        Course course = courseService.findById(courseId);
        List<Attendance> attendanceList = attendanceService.findByCourseId(courseId);
        Map<String, Object> stats = attendanceService.getCourseStats(courseId);
        model.addAttribute("course", course);
        model.addAttribute("attendanceList", attendanceList);
        model.addAttribute("stats", stats);
        return "teacher/attendanceStats";
    }

    /**
     * 导出考勤报表
     */
    @GetMapping("/exportAttendance")
    public void exportAttendance(Integer courseId, HttpServletResponse response) {
        try {
            Course course = courseService.findById(courseId);
            List<Attendance> attendanceList = attendanceService.findByCourseId(courseId);
            
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", 
                "attachment; filename=考勤报表_" + course.getCourseName() + ".csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("序号,日期,学生学号,学生姓名,状态,备注\n");
            int i = 1;
            for (Attendance a : attendanceList) {
                response.getWriter().write(String.format("%d,%s,%s,%s,%s,%s\n",
                    i++,
                    a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : "",
                    a.getStudentNo() != null ? a.getStudentNo() : "",
                    a.getStudentName() != null ? a.getStudentName() : "",
                    attendanceService.getStatusText(a.getStatus()),
                    a.getRemark() != null ? a.getRemark() : ""));
            }
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== 作业管理 ====================

    /**
     * 作业管理列表页（先选课程）
     */
    @GetMapping("/homeworkManagement")
    public String homeworkManagement(Model model, HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        if(teacher == null) return "redirect:/teacher/login";
        List<Course> courseList = teacherService.getMyCourseList(teacher.getId());
        model.addAttribute("courseList", courseList);
        return "teacher/homeworkManagement";
    }

    /**
     * 某课程的作业列表
     */
    @GetMapping("/homeworkList")
    public String homeworkList(@RequestParam Integer courseId, Model model, HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        if(teacher == null) return "redirect:/teacher/login";
        Course course = courseService.findById(courseId);
        List<Homework> homeworkList = homeworkService.findByCourseId(courseId);
        model.addAttribute("course", course);
        model.addAttribute("homeworkList", homeworkList);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg", msg);
            session.removeAttribute("msg");
        }
        return "teacher/homeworkList";
    }

    /**
     * 发布作业页面
     */
    @GetMapping("/addHomework")
    public String addHomework(@RequestParam Integer courseId, Model model){
        Course course = courseService.findById(courseId);
        model.addAttribute("course", course);
        return "teacher/addHomework";
    }

    /**
     * 保存发布作业
     */
    @PostMapping("/saveHomework")
    public String saveHomework(Homework homework,
                                @RequestParam(required = false) MultipartFile attachment,
                                HttpSession session){
        Teacher teacher = (Teacher) session.getAttribute("loginUser");
        homework.setTeacherId(teacher.getId());
        // 处理附件上传
        if(attachment != null && !attachment.isEmpty()){
            try {
                String uploadDir = System.getProperty("user.dir") + "/uploads/homework/";
                java.io.File dir = new java.io.File(uploadDir);
                if(!dir.exists()) dir.mkdirs();
                String fileName = System.currentTimeMillis() + "_" + attachment.getOriginalFilename();
                java.io.File destFile = new java.io.File(uploadDir + fileName);
                attachment.transferTo(destFile);
                homework.setAttachmentName(attachment.getOriginalFilename());
                homework.setAttachmentPath("/uploads/homework/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        homeworkService.add(homework);
        session.setAttribute("msg", "作业发布成功");
        return "redirect:/teacher/homeworkList?courseId=" + homework.getCourseId();
    }

    /**
     * 编辑作业页面
     */
    @GetMapping("/editHomework")
    public String editHomework(@RequestParam Integer id, Model model){
        Homework hw = homeworkService.findById(id);
        model.addAttribute("homework", hw);
        model.addAttribute("course", courseService.findById(hw.getCourseId()));
        return "teacher/editHomework";
    }

    /**
     * 更新作业
     */
    @PostMapping("/updateHomework")
    public String updateHomework(Homework homework,
                                  @RequestParam(required = false) MultipartFile attachment,
                                  HttpSession session){
        Homework existing = homeworkService.findById(homework.getId());
        if(attachment != null && !attachment.isEmpty()){
            try {
                String uploadDir = System.getProperty("user.dir") + "/uploads/homework/";
                java.io.File dir = new java.io.File(uploadDir);
                if(!dir.exists()) dir.mkdirs();
                String fileName = System.currentTimeMillis() + "_" + attachment.getOriginalFilename();
                java.io.File destFile = new java.io.File(uploadDir + fileName);
                attachment.transferTo(destFile);
                homework.setAttachmentName(attachment.getOriginalFilename());
                homework.setAttachmentPath("/uploads/homework/" + fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            homework.setAttachmentName(existing.getAttachmentName());
            homework.setAttachmentPath(existing.getAttachmentPath());
        }
        homeworkService.update(homework);
        session.setAttribute("msg", "作业修改成功");
        return "redirect:/teacher/homeworkList?courseId=" + homework.getCourseId();
    }

    /**
     * 删除作业
     */
    @GetMapping("/deleteHomework")
    public String deleteHomework(@RequestParam Integer id, HttpSession session){
        Homework hw = homeworkService.findById(id);
        homeworkService.delete(id);
        session.setAttribute("msg", "作业已删除");
        return "redirect:/teacher/homeworkList?courseId=" + hw.getCourseId();
    }

    /**
     * 下载作业附件
     */
    @GetMapping("/downloadHomeworkAttachment")
    public void downloadHomeworkAttachment(@RequestParam Integer id, HttpServletResponse response){
        try {
            Homework hw = homeworkService.findById(id);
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

    /**
     * 查看学生作业提交情况
     */
    @GetMapping("/homeworkSubmissions")
    public String homeworkSubmissions(@RequestParam Integer homeworkId, Model model, HttpSession session){
        Homework hw = homeworkService.findById(homeworkId);
        List<HomeworkSubmission> submissions = homeworkService.findSubmissionsByHomeworkId(homeworkId);
        List<Map<String, Object>> unsubmitted = homeworkService.findUnsubmittedStudents(homeworkId);
        Course course = courseService.findById(hw.getCourseId());
        model.addAttribute("homework", hw);
        model.addAttribute("course", course);
        model.addAttribute("submissions", submissions);
        model.addAttribute("unsubmitted", unsubmitted);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg", msg);
            session.removeAttribute("msg");
        }
        return "teacher/homeworkSubmissions";
    }

    /**
     * 批改作业页面
     */
    @GetMapping("/gradeHomework")
    public String gradeHomework(@RequestParam Integer submissionId, Model model){
        HomeworkSubmission submission = homeworkService.findSubmissionById(submissionId);
        Homework hw = homeworkService.findById(submission.getHomeworkId());
        model.addAttribute("submission", submission);
        model.addAttribute("homework", hw);
        return "teacher/gradeHomework";
    }

    /**
     * 保存作业批改结果
     */
    @PostMapping("/saveHomeworkGrade")
    public String saveHomeworkGrade(@RequestParam Integer submissionId,
                             @RequestParam Integer score,
                             @RequestParam String comment,
                             HttpSession session){
        homeworkService.grade(submissionId, score, comment);
        HomeworkSubmission sub = homeworkService.findSubmissionById(submissionId);
        session.setAttribute("msg", "批改完成");
        return "redirect:/teacher/homeworkSubmissions?homeworkId=" + sub.getHomeworkId();
    }

    /**
     * 下载学生提交的作业文件
     */
    @GetMapping("/downloadSubmission")
    public void downloadSubmission(@RequestParam Integer submissionId, HttpServletResponse response){
        try {
            HomeworkSubmission sub = homeworkService.findSubmissionById(submissionId);
            if(sub.getFilePath() == null) return;
            java.io.File file = new java.io.File(System.getProperty("user.dir") + sub.getFilePath());
            if(!file.exists()) return;
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + sub.getFileName() + "\"");
            java.nio.file.Files.copy(file.toPath(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
