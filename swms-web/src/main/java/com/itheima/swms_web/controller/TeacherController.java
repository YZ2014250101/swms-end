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
import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;


import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@RestController
@RequestMapping("/api/teacher")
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


        // 教师个人信息（仅教师可访问）
    @GetMapping("/myInfo")
    public Result<Map<String, Object>> myInfo(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Teacher teacher = teacherService.findById(userId);
        // 添加当前学期信息
        Semester currentSemester = semesterService.findCurrent();
        Map<String, Object> map = new HashMap<>();
        map.put("teacher", teacher);
        map.put("currentSemester", currentSemester);
        return Result.success(map);
    }

    // 新增学生
    @PostMapping("/addStudent")
    public Result<Map<String, Object>> add(Student student, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 根据学号查询学生，判断是否存在
        Student existStu = studentService.getByStudentId(student.getStudentId());
        if(existStu != null){
            return Result.fail(400, "该学号学生已存在！");
        }
        // 不存在则新增
        studentService.add(student);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "添加成功");
        return Result.success(map);
    }

    // 编辑回显学生数据
    @GetMapping("/toEdit")
    public Result<Map<String, Object>> toEdit(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Student stu = studentService.findById(id);
        Map<String, Object> map = new HashMap<>();
        map.put("stu", stu);
        return Result.success(map);
    }

    // 提交编辑更新
    @PostMapping("/update")
    public Result<Map<String, Object>> update(Student student, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        studentService.update(student);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    // 删除学生
    @GetMapping("/deleteStudent")
    public Result<Map<String, Object>> delete(@RequestParam Integer studentId,@RequestParam Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        teacherService.deleteStudent(studentId,courseId);
        courseService.decSelectedNum(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        map.put("courseId", courseId);
        return Result.success(map);
    }


    /**
     * 1. 所授课程列表（学期授课清单 / 教师个人课表页面，共用页面）
     * 同时传递当前学期信息，供页面显示成绩录入时间
     */
    @GetMapping("/myCourse")
    public Result<Map<String, Object>> myCourse(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> courseList = teacherService.getMyCourseList(userId);
        // 添加当前学期信息（包含成绩录入时间）
        Semester currentSemester = semesterService.findCurrent();
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseList);
        map.put("currentSemester", currentSemester);
        return Result.success(map);
    }

    /**
     * 2. 根据课程id 查询选课学生名单
     */
    @GetMapping("/studentList")
    public Result<Map<String, Object>> studentList(@RequestParam Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("studentList", studentList);
        map.put("courseId", courseId);
        return Result.success(map);
    }

    /**
     * 将学生添加到课程（教师端手动添加选课学生）
     * 根据学号查找已有学生，若不存在则提示错误
     */
    @PostMapping("/addStudentToCourse")
    public Result<Map<String, Object>> addStudentToCourse(@RequestParam Integer courseId,
                                                          @RequestParam String studentNo,
                                                          HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 1. 根据学号查找学生
        Student student = studentService.getByStudentId(studentNo);
        if (student == null) {
            return Result.fail(400, "您输入的信息有误或学生不存在");
        }

        // 2. 检查是否已经选了该课程
        StudentCourse exist = studentCourseMapper.findByStuAndCourse(student.getId(), courseId);
        if (exist != null) {
            return Result.fail(400, "该学生已经在本课程名单中");
        }

        // 3. 插入选课记录
        StudentCourse sc = new StudentCourse();
        sc.setStudentId(student.getId());
        sc.setCourseId(courseId);
        studentCourseMapper.insert(sc);

        // 4. 课程选课人数+1
        courseService.incSelectedNum(courseId);

        Map<String, Object> map = new HashMap<>();
        map.put("msg", "学生 " + student.getName() + " 添加成功");
        return Result.success(map);
    }

    // 执行修改密码
    @PostMapping("/doChangePassword")
    public Result<Map<String, Object>> doChangePassword(String oldPassword, String newPassword, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        int res = teacherService.changePassword(userId, oldPassword, newPassword);
        if(res == 1){
            Map<String, Object> map = new HashMap<>();
            map.put("msg", "密码修改成功");
            return Result.success(map);
        }else if(res == 2){
            return Result.fail(400, "原密码错误");
        }else{
            return Result.fail(400, "修改失败");
        }
    }

    // ==================== 课程公告管理接口 ====================

    /**
     * 教师发布的公告列表
     */
    @GetMapping("/myAnnouncementList")
    public Result<Map<String, Object>> myAnnouncementList(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 查询该教师发布的所有公告
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", announcementService.findByPublisher(userId, "teacher"));
        return Result.success(map);
    }

    /**
     * 提交新增课程公告
     */
    @PostMapping("/addAnnouncement")
    public Result<Map<String, Object>> addAnnouncement(Announcement announcement, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcement.setPublisherId(userId);
        announcement.setPublisherRole("teacher");
        // 教师发布的公告需要审核，状态设置为待审核
        announcement.setStatus(0);
        announcement.setIsTop(0);
        announcementService.add(announcement);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "公告发布成功，等待审核");
        return Result.success(map);
    }

    /**
     * 提交编辑公告
     */
    @PostMapping("/updateAnnouncement")
    public Result<Map<String, Object>> updateAnnouncement(Announcement announcement, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 教师修改公告后重置为待审核状态
        announcement.setStatus(0);
        announcement.setIsTop(0);
        announcementService.update(announcement);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "公告修改成功");
        return Result.success(map);
    }

    /**
     * 删除公告
     */
    @GetMapping("/deleteAnnouncement")
    public Result<Map<String, Object>> deleteAnnouncement(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    /**
     * 查看公告详情
     */
    @GetMapping("/announcementDetail")
    public Result<Map<String, Object>> announcementDetail(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcement", announcementService.findById(id));
        return Result.success(map);
    }

    // ==================== 选课学生管理接口 ====================

    /**
     * 选课学生名单列表
     */
    @GetMapping("/studentListForGrade")
    public Result<Map<String, Object>> studentListForGrade(Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 获取该课程的选课学生列表
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        Course course = courseService.findById(courseId);
        // 检查成绩录入时间
        Map<String, Object> map = new HashMap<>();
        map.put("studentList", studentList);
        map.put("course", course);
        map.put("currentSemester", semesterService.findCurrent());
        return Result.success(map);
    }

    /**
     * 导出选课学生名单（CSV）
     */
    @GetMapping("/exportStudentList")
    public void exportStudentList(Integer courseId, HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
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
    public Result<Map<String, Object>> gradeInput(Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 获取该教师该课程的所有学生成绩记录
        List<Grade> gradeList = gradeService.findByCourseAndTeacher(courseId, userId);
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

        Map<String, Object> map = new HashMap<>();
        map.put("gradeList", gradeList);
        map.put("studentList", studentList);
        map.put("course", course);
        map.put("currentSemester", semesterService.findCurrent());
        map.put("gradeInputAllowed", gradeInputAllowed);
        map.put("gradeInputMsg", gradeInputMsg);
        return Result.success(map);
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
    public Result<Map<String, Object>> saveGrade(Grade grade, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 成绩录入开关校验：未开启或课程不属于已开启学期时拒绝保存
        if (!isGradeInputAllowedForCourse(grade.getCourseId())) {
            return Result.fail(400, "当前不允许录入该课程成绩");
        }
        grade.setTeacherId(userId);
        Grade existing = gradeService.findByStudentAndCourse(grade.getStudentId(), grade.getCourseId());
        if (existing != null) {
            // 已存在则更新
            grade.setId(existing.getId());
            gradeService.update(grade);
        } else {
            // 不存在则新增
            gradeService.add(grade);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "成绩保存成功");
        return Result.success(map);
    }

    /**
     * 批量保存成绩
     * 受成绩录入开关控制：未开启或课程不属于已开启学期时拒绝保存
     */
    @PostMapping("/batchSaveGrade")
    public Result<Map<String, Object>> batchSaveGrade(@RequestParam("studentIds") List<Integer> studentIds,
                                                     @RequestParam("courseId") Integer courseId,
                                                     @RequestParam(value = "dailyScores", required = false) List<Double> dailyScores,
                                                     @RequestParam(value = "finalScores", required = false) List<Double> finalScores,
                                                     HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 成绩录入开关校验
        if (!isGradeInputAllowedForCourse(courseId)) {
            return Result.fail(400, "当前不允许录入该课程成绩");
        }
        // 遍历保存每个学生的成绩
        for (int i = 0; i < studentIds.size(); i++) {
            Grade grade = new Grade();
            grade.setStudentId(studentIds.get(i));
            grade.setCourseId(courseId);
            grade.setTeacherId(userId);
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
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批量保存成功");
        return Result.success(map);
    }

    /**
     * 发布成绩（审核通过）
     */
    @GetMapping("/publishGrade")
    public Result<Map<String, Object>> publishGrade(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        gradeService.publish(id);
        Grade grade = gradeService.findById(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "成绩已发布");
        map.put("grade", grade);
        return Result.success(map);
    }

    /**
     * 批量发布成绩
     */
    @PostMapping("/batchPublishGrade")
    public Result<Map<String, Object>> batchPublishGrade(@RequestParam("ids") List<Integer> ids,
                                                         @RequestParam(value = "courseId", required = false) Integer courseId,
                                                         HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        gradeService.publishBatch(ids);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批量发布成功");
        return Result.success(map);
    }

    /**
     * 删除成绩
     */
    @GetMapping("/deleteGrade")
    public Result<Map<String, Object>> deleteGrade(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Grade grade = gradeService.findById(id);
        Integer courseId = grade != null ? grade.getCourseId() : null;
        gradeService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        map.put("courseId", courseId);
        return Result.success(map);
    }

    // ==================== 成绩导入导出接口 ====================

    /**
     * 导出成绩为CSV
     */
    @GetMapping("/exportGrade")
    public void exportGrade(Integer courseId, HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
            List<Grade> gradeList = gradeService.findByCourseAndTeacher(courseId, userId);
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
     * 下载成绩导入模板
     */
    @GetMapping("/downloadGradeTemplate")
    public void downloadGradeTemplate(HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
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
    public Result<Map<String, Object>> importGrade(@RequestParam("file") MultipartFile file,
                                                  @RequestParam("courseId") Integer courseId,
                                                  HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        try {
            Teacher teacher = teacherService.findById(userId);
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

            Map<String, Object> map = new HashMap<>();
            if (!gradeList.isEmpty()) {
                gradeService.batchImport(gradeList);
                map.put("msg", "导入成功" + successCount + "条，失败" + failCount + "条");
                return Result.success(map);
            } else {
                return Result.fail(400, "导入失败，没有有效的学生数据");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(400, "导入失败：" + e.getMessage());
        }
    }

    // ==================== 成绩审核和申诉接口 ====================

    /**
     * 成绩审核列表
     */
    @GetMapping("/gradeReviewList")
    public Result<Map<String, Object>> gradeReviewList(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        // 查询该教师待审核的成绩
        List<Grade> allGrades = gradeService.findByTeacherId(userId);
        List<Grade> pendingList = new ArrayList<>();
        for (Grade g : allGrades) {
            if (g.getStatus() != null && g.getStatus() == 0) {
                pendingList.add(g);
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("gradeList", pendingList);
        return Result.success(map);
    }

    /**
     * 申诉列表
     */
    @GetMapping("/appealList")
    public Result<Map<String, Object>> appealList(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("gradeList", gradeService.findAppealPending());
        return Result.success(map);
    }

    /**
     * 处理申诉
     */
    @PostMapping("/handleAppeal")
    public Result<Map<String, Object>> handleAppeal(Integer id, Integer appealStatus, String appealReason, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        gradeService.handleAppeal(id, appealStatus, appealReason);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "申诉处理成功");
        return Result.success(map);
    }

    /**
     * 驳回成绩
     */
    @GetMapping("/rejectGrade")
    public Result<Map<String, Object>> rejectGrade(Integer id, String rejectReason, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Grade grade = gradeService.findById(id);
        Integer courseId = grade != null ? grade.getCourseId() : null;
        gradeService.reject(id, rejectReason);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "成绩已驳回");
        map.put("courseId", courseId);
        return Result.success(map);
    }

    // ==================== 成绩统计分析接口 ====================

    /**
     * 成绩统计
     */
    @GetMapping("/gradeStats")
    public Result<Map<String, Object>> gradeStats(Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(courseId);
        Map<String, Object> stats = gradeService.getCourseStats(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        map.put("stats", stats);
        return Result.success(map);
    }

    /**
     * 成绩管理主页（选择课程）
     */
    @GetMapping("/gradeManagement")
    public Result<Map<String, Object>> gradeManagement(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> courseList = teacherService.getMyCourseList(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseList);
        return Result.success(map);
    }

    // ==================== 考勤管理接口 ====================

    /**
     * 考勤管理主页（选择课程）
     */
    @GetMapping("/attendanceManagement")
    public Result<Map<String, Object>> attendanceManagement(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> courseList = teacherService.getMyCourseList(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseList);
        return Result.success(map);
    }

    /**
     * 课堂考勤（选择日期进行考勤登记）
     */
    @GetMapping("/attendanceCheck")
    public Result<Map<String, Object>> attendanceCheck(Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(courseId);
        List<Student> studentList = teacherService.getStudentListByCourse(courseId);
        List<Attendance> todayList = attendanceService.findByCourseAndDate(courseId,
            java.time.LocalDate.now().toString());
        Map<String, Object> stats = attendanceService.getCourseStats(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("hours", course.getHours());
        map.put("course", course);
        map.put("studentList", studentList);
        map.put("todayList", todayList);
        map.put("stats", stats);
        map.put("todayDate", java.time.LocalDate.now().toString());
        return Result.success(map);
    }

    /**
     * 保存单条考勤记录
     */
    @PostMapping("/saveAttendance")
    public Result<Map<String, Object>> saveAttendance(Attendance attendance, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        attendance.setTeacherId(userId);
        if (attendance.getId() != null) {
            attendanceService.update(attendance);
        } else {
            attendanceService.add(attendance);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "考勤保存成功");
        return Result.success(map);
    }

    /**
     * 批量保存考勤
     */
    @PostMapping("/batchSaveAttendance")
    public Result<Map<String, Object>> batchSaveAttendance(@RequestParam("studentIds") List<Integer> studentIds,
                                                           @RequestParam("courseId") Integer courseId,
                                                           @RequestParam("attendanceDate") String attendanceDate,
                                                           @RequestParam(value = "statuses", required = false) List<Integer> statuses,
                                                           HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Attendance> list = new ArrayList<>();
        for (int i = 0; i < studentIds.size(); i++) {
            Attendance att = new Attendance();
            att.setStudentId(studentIds.get(i));
            att.setCourseId(courseId);
            att.setTeacherId(userId);
            att.setAttendanceDate(java.time.LocalDate.parse(attendanceDate));
            att.setTimeSection("第1-2节");
            att.setStatus(statuses != null && i < statuses.size() ? statuses.get(i) : 1);
            list.add(att);
        }
        attendanceService.batchAdd(list);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批量保存成功");
        return Result.success(map);
    }

    /**
     * 编辑考勤记录回显
     */
    @GetMapping("/editAttendance")
    public Result<Map<String, Object>> editAttendance(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("attendance", attendanceService.findById(id));
        return Result.success(map);
    }

    /**
     * 提交修改
     */
    @PostMapping("/updateAttendance")
    public Result<Map<String, Object>> updateAttendance(Attendance attendance, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Attendance existing = attendanceService.findById(attendance.getId());
        Integer courseId = existing != null ? existing.getCourseId() : null;
        attendanceService.update(attendance);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        map.put("courseId", courseId);
        return Result.success(map);
    }

    /**
     * 删除考勤记录
     */
    @GetMapping("/deleteAttendance")
    public Result<Map<String, Object>> deleteAttendance(Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Attendance att = attendanceService.findById(id);
        Integer courseId = att != null ? att.getCourseId() : null;
        attendanceService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        map.put("courseId", courseId);
        return Result.success(map);
    }

    /**
     * 考勤报表（班级考勤统计）
     */
    @GetMapping("/attendanceStats")
    public Result<Map<String, Object>> attendanceStats(Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(courseId);
        List<Attendance> attendanceList = attendanceService.findByCourseId(courseId);
        Map<String, Object> stats = attendanceService.getCourseStats(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        map.put("attendanceList", attendanceList);
        map.put("stats", stats);
        return Result.success(map);
    }

    /**
     * 导出考勤报表
     */
    @GetMapping("/exportAttendance")
    public void exportAttendance(Integer courseId, HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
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
     * 作业管理列表（先选课程）
     */
    @GetMapping("/homeworkManagement")
    public Result<Map<String, Object>> homeworkManagement(HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<Course> courseList = teacherService.getMyCourseList(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseList);
        return Result.success(map);
    }

    /**
     * 某课程的作业列表
     */
    @GetMapping("/homeworkList")
    public Result<Map<String, Object>> homeworkList(@RequestParam Integer courseId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(courseId);
        List<Homework> homeworkList = homeworkService.findByCourseId(courseId);
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        map.put("homeworkList", homeworkList);
        return Result.success(map);
    }

    /**
     * 保存发布作业
     */
    @PostMapping("/saveHomework")
    public Result<Map<String, Object>> saveHomework(Homework homework,
                                                    @RequestParam(required = false) MultipartFile attachment,
                                                    HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        homework.setTeacherId(userId);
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
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "作业发布成功");
        return Result.success(map);
    }

    /**
     * 更新作业
     */
    @PostMapping("/updateHomework")
    public Result<Map<String, Object>> updateHomework(Homework homework,
                                                      @RequestParam(required = false) MultipartFile attachment,
                                                      HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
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
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "作业修改成功");
        return Result.success(map);
    }

    /**
     * 删除作业
     */
    @GetMapping("/deleteHomework")
    public Result<Map<String, Object>> deleteHomework(@RequestParam Integer id, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Homework hw = homeworkService.findById(id);
        homeworkService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "作业已删除");
        return Result.success(map);
    }

    /**
     * 下载作业附件
     */
    @GetMapping("/downloadHomeworkAttachment")
    public void downloadHomeworkAttachment(@RequestParam Integer id, HttpServletResponse response, HttpServletRequest request){
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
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
    public Result<Map<String, Object>> homeworkSubmissions(@RequestParam Integer homeworkId, HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Homework hw = homeworkService.findById(homeworkId);
        List<HomeworkSubmission> submissions = homeworkService.findSubmissionsByHomeworkId(homeworkId);
        List<Map<String, Object>> unsubmitted = homeworkService.findUnsubmittedStudents(homeworkId);
        Course course = courseService.findById(hw.getCourseId());
        Map<String, Object> map = new HashMap<>();
        map.put("homework", hw);
        map.put("course", course);
        map.put("submissions", submissions);
        map.put("unsubmitted", unsubmitted);
        return Result.success(map);
    }

    /**
     * 保存作业批改结果
     */
    @PostMapping("/saveHomeworkGrade")
    public Result<Map<String, Object>> saveHomeworkGrade(@RequestParam Integer submissionId,
                                                         @RequestParam Integer score,
                                                         @RequestParam String comment,
                                                         HttpServletRequest request){
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        homeworkService.grade(submissionId, score, comment);
        HomeworkSubmission sub = homeworkService.findSubmissionById(submissionId);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批改完成");
        map.put("homeworkId", sub.getHomeworkId());
        return Result.success(map);
    }

    /**
     * 下载学生提交的作业文件
     */
    @GetMapping("/downloadSubmission")
    public void downloadSubmission(@RequestParam Integer submissionId, HttpServletResponse response, HttpServletRequest request){
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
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
