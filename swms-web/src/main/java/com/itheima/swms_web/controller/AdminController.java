package com.itheima.swms_web.controller;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.entity.Semester;
import com.itheima.swms_web.entity.ExamSchedule;
import com.itheima.swms_web.entity.Announcement;
import com.itheima.swms_web.entity.AnnouncementCategory;
import com.itheima.swms_web.entity.Department;
import com.itheima.swms_web.entity.Major;
import com.itheima.swms_web.entity.ClassInfo;
import com.itheima.swms_web.entity.SystemLog;
import com.itheima.swms_web.entity.SystemConfig;
import com.itheima.swms_web.entity.Admin;

import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.service.CourseService;
import com.itheima.swms_web.service.SystemConfigService;
import com.itheima.swms_web.service.SemesterService;
import com.itheima.swms_web.service.ExamScheduleService;
import com.itheima.swms_web.service.AnnouncementService;
import com.itheima.swms_web.service.AnnouncementCategoryService;
import com.itheima.swms_web.service.DepartmentService;
import com.itheima.swms_web.service.MajorService;
import com.itheima.swms_web.service.ClassInfoService;
import com.itheima.swms_web.service.SystemLogService;
import com.itheima.swms_web.mapper.StudentCourseMapper;
import com.itheima.swms_web.mapper.VisitLogMapper;

import com.itheima.swms_web.util.JwtUtil;
import com.itheima.swms_web.util.Result;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.dao.DuplicateKeyException;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Resource
    private AdminService adminService;
    @Resource
    private StudentService studentService;
    @Resource
    private TeacherService teacherService;
    @Resource
    private CourseService courseService;
    @Resource
    private SystemConfigService systemConfigService;
    @Resource
    private SemesterService semesterService;
    @Resource
    private ExamScheduleService examScheduleService;
    @Resource
    private AnnouncementService announcementService;
    @Resource
    private AnnouncementCategoryService announcementCategoryService;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private MajorService majorService;
    @Resource
    private ClassInfoService classInfoService;
    @Resource
    private SystemLogService systemLogService;
    @Resource
    private StudentCourseMapper studentCourseMapper;
    @Resource
    private VisitLogMapper visitLogMapper;


    // 管理员个人信息
    @GetMapping("/myInfo")
    public Result<Map<String, Object>> myInfo(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Admin admin = adminService.findById(userId);
        Map<String, Object> map = new HashMap<>();
        map.put("admin", admin);
        return Result.success(map);
    }

    // 学生列表
    @GetMapping("/studentList")
    public Result<Map<String, Object>> studentList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("stuList", studentService.findAll());
        return Result.success(map);
    }

    // 教师列表
    @GetMapping("/teacherList")
    public Result<Map<String, Object>> teacherList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("teaList", teacherService.findAll());
        return Result.success(map);
    }

    // 课程列表（管理员管理）
    @GetMapping("/courseList")
    public Result<Map<String, Object>> courseList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseService.selectAllCourse());
        map.put("globalSelectable", systemConfigService.getGlobalSelectable());
        map.put("selectStartTime", systemConfigService.getSelectStartTime());
        map.put("selectEndTime", systemConfigService.getSelectEndTime());
        return Result.success(map);
    }

    // 切换课程选课开关
    @GetMapping("/toggleSelectable")
    public Result<Map<String, Object>> toggleSelectable(Integer id, Integer selectable, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        courseService.updateSelectable(id, selectable);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "操作成功");
        return Result.success(map);
    }

    // 切换选课总开关
    @GetMapping("/toggleGlobalSelectable")
    public Result<Map<String, Object>> toggleGlobalSelectable(Integer enabled, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        systemConfigService.setGlobalSelectable(enabled == 1);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "操作成功");
        return Result.success(map);
    }

    /**
     * 获取选课时间段配置
     */
    @GetMapping("/toSetSelectTime")
    public Result<Map<String, Object>> toSetSelectTime(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("startTime", systemConfigService.getSelectStartTime());
        map.put("endTime", systemConfigService.getSelectEndTime());
        return Result.success(map);
    }

    /**
     * 提交设置选课时间段请求
     */
    @PostMapping("/setSelectTime")
    public Result<Map<String, Object>> setSelectTime(
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        startTime = startTime.trim();
        endTime = endTime.trim();
        systemConfigService.setSelectTimeRange(startTime, endTime);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "设置成功");
        return Result.success(map);
    }

    /**
     * 清空选课时间段设置
     */
    @GetMapping("/clearSelectTime")
    public Result<Map<String, Object>> clearSelectTime(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        systemConfigService.setSelectTimeRange("", "");
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "已清空选课时间段");
        return Result.success(map);
    }

    /**
     * 获取新增课程所需数据（教师列表）
     */
    @GetMapping("/toAddCourse")
    public Result<Map<String, Object>> toAddCourse(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    /**
     * 校验课程编号格式
     * 格式规则：YY{1|2}XXX，共6位数字
     */
    private boolean isValidCourseNo(String courseNo) {
        return courseNo != null && courseNo.matches("^\\d{2}[12]\\d{3}$");
    }

    /**
     * 提交新增课程请求
     */
    @PostMapping("/addCourse")
    public Result<Map<String, Object>> addCourse(
            @RequestParam("courseNo") String courseNo,
            @RequestParam("courseName") String courseName,
            @RequestParam("teacherId") Integer teacherId,
            @RequestParam("credit") Integer credit,
            @RequestParam("maxNum") Integer maxNum,
            @RequestParam("weekDay") Integer weekDay,
            @RequestParam("startSection") Integer startSection,
            @RequestParam("endSection") Integer endSection,
            @RequestParam("classroom") String classroom,
            @RequestParam("weekRange") String weekRange,
            HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (!isValidCourseNo(courseNo)) {
            return Result.fail(400, "课程编号格式错误，需为6位数字：YY+S+XXX（如251001，25=2025年，1=第一学期，001=序号）");
        }

        Course course = new Course();
        course.setCourseNo(courseNo);
        course.setCourseName(courseName);
        course.setTeacherId(teacherId);
        course.setCredit(credit);
        course.setMaxNum(maxNum);

        Schedule schedule = new Schedule();
        schedule.setWeekDay(weekDay);
        schedule.setStartSection(startSection);
        schedule.setEndSection(endSection);
        schedule.setClassroom(classroom);
        schedule.setWeekRange(weekRange);

        courseService.addCourse(course, java.util.Arrays.asList(schedule));

        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增课程成功");
        return Result.success(map);
    }

    /**
     * 获取课程信息（用于设置考试时间）
     */
    @GetMapping("/toSetExamTime")
    public Result<Map<String, Object>> toSetExamTime(@RequestParam("id") Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Course course = courseService.findById(id);
        Map<String, Object> map = new HashMap<>();
        map.put("course", course);
        return Result.success(map);
    }

    /**
     * 保存课程考试时间
     */
    @PostMapping("/saveExamTime")
    public Result<Map<String, Object>> saveExamTime(
            @RequestParam("id") Integer id,
            @RequestParam("examStartTime") String examStartTime,
            @RequestParam("examEndTime") String examEndTime,
            HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        examStartTime = examStartTime.trim();
        examEndTime = examEndTime.trim();
        courseService.updateExamTime(id, examStartTime, examEndTime);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "考试时间保存成功");
        return Result.success(map);
    }

    /**
     * 提交新增学生请求
     */
    @PostMapping("/addStudent")
    public Result<Map<String, Object>> addStudent(Student student, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        adminService.addStudent(student);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增学生成功");
        return Result.success(map);
    }

    /**
     * 提交新增教师请求
     */
    @PostMapping("/addTeacher")
    public Result<Map<String, Object>> addTeacher(
            @RequestParam("teacherId") String teacherId,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("name") String name,
            @RequestParam("age") Integer age,
            @RequestParam("gender") String gender,
            @RequestParam("department") String department,
            @RequestParam("title") String title,
            HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Teacher teacher = new Teacher();
        teacher.setTeacherId(teacherId);
        teacher.setUsername(username);
        teacher.setPassword(password);
        teacher.setName(name);
        teacher.setAge(age);
        teacher.setGender(gender);
        teacher.setDepartment(department);
        teacher.setTitle(title);
        teacherService.add(teacher);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增教师成功");
        return Result.success(map);
    }

    // 获取学生信息（编辑回显）
    @GetMapping("/toEdit")
    public Result<Map<String, Object>> toEdit(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Student stu = studentService.findById(id);
        Map<String, Object> map = new HashMap<>();
        map.put("stu", stu);
        return Result.success(map);
    }

    // 获取教师信息（编辑回显）
    @GetMapping("/toEditTea")
    public Result<Map<String, Object>> toEditTea(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Teacher tea = teacherService.findById(id);
        Map<String, Object> map = new HashMap<>();
        map.put("tea", tea);
        return Result.success(map);
    }

    // 提交学生编辑更新
    @PostMapping("/update")
    public Result<Map<String, Object>> update(Student student, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        studentService.update(student);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    // 提交教师编辑更新
    @PostMapping("/updateTea")
    public Result<Map<String, Object>> updateTea(Teacher teacher, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        teacherService.update(teacher);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    // 启用/禁用学生账号
    @GetMapping("/updateStuStatus")
    public Result<Map<String, Object>> updateStuStatus(Integer id, Integer status, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        studentService.updateStuStatus(id, status);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "操作成功");
        return Result.success(map);
    }

    // 启用/禁用教师账号
    @GetMapping("/updateTeaStatus")
    public Result<Map<String, Object>> updateTeaStatus(Integer id, Integer status, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        teacherService.updateTeaStatus(id, status);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "操作成功");
        return Result.success(map);
    }

    // 重置密码 统一学生初始密码 123456
    @GetMapping("/resetStuPwd")
    public Result<Map<String, Object>> resetStuPwd(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        studentService.resetStuPwd(id, "123456");
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "密码已重置为123456");
        return Result.success(map);
    }

    // 重置密码 统一教师初始密码 123456
    @GetMapping("/resetTeaPwd")
    public Result<Map<String, Object>> resetTeaPwd(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        teacherService.resetTeaPwd(id, "123456");
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "密码已重置为123456");
        return Result.success(map);
    }

    // 删除学生
    @GetMapping("/delete")
    public Result<Map<String, Object>> delete(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        studentService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    // 执行导入学生
    @PostMapping("/importStudent")
    public Result<Map<String, Object>> importStudent(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        try {
            int count = studentService.importExcel(file);
            map.put("msg", "导入成功！共新增" + count + "条学生数据");
            return Result.success(map);
        } catch (DuplicateKeyException e) {
            return Result.fail(400, "导入失败：Excel内存在数据库已存在的学号，请勿重复导入！");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(400, "导入失败：" + e.getMessage());
        }
    }

    // 执行修改密码
    @PostMapping("/doChangePassword")
    public Result<Map<String, Object>> doChangePassword(String oldPassword, String newPassword, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        int res = adminService.changePassword(userId, oldPassword, newPassword);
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

    // ==================== 学期管理接口 ====================

    /**
     * 学期列表
     */
    @GetMapping("/semesterList")
    public Result<Map<String, Object>> semesterList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("semesterList", semesterService.findAll());
        map.put("currentSemester", semesterService.findCurrent());
        map.put("gradeInputSemester", semesterService.findGradeInputSemester());
        return Result.success(map);
    }

    /**
     * 开启/关闭指定学期的成绩录入功能
     */
    @GetMapping("/toggleGradeInput")
    public Result<Map<String, Object>> toggleGradeInput(Integer id, Integer enabled, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.setGradeInputEnabled(id, enabled);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "操作成功");
        return Result.success(map);
    }

    /**
     * 提交新增学期
     */
    @PostMapping("/addSemester")
    public Result<Map<String, Object>> addSemester(Semester semester, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.add(semester);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增学期成功");
        return Result.success(map);
    }

    /**
     * 获取学期信息（编辑回显）
     */
    @GetMapping("/toEditSemester")
    public Result<Map<String, Object>> toEditSemester(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("semester", semesterService.findById(id));
        return Result.success(map);
    }

    /**
     * 提交编辑学期
     */
    @PostMapping("/updateSemester")
    public Result<Map<String, Object>> updateSemester(Semester semester, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.update(semester);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    /**
     * 删除学期
     */
    @GetMapping("/deleteSemester")
    public Result<Map<String, Object>> deleteSemester(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    /**
     * 设置当前学期
     */
    @GetMapping("/setCurrentSemester")
    public Result<Map<String, Object>> setCurrentSemester(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.setCurrent(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "设置成功");
        return Result.success(map);
    }

    /**
     * 更新学期状态
     */
    @GetMapping("/updateSemesterStatus")
    public Result<Map<String, Object>> updateSemesterStatus(Integer id, Integer status, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        semesterService.updateStatus(id, status);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "状态更新成功");
        return Result.success(map);
    }

    // ==================== 考试安排管理接口 ====================

    /**
     * 考试安排列表
     */
    @GetMapping("/examScheduleList")
    public Result<Map<String, Object>> examScheduleList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("examScheduleList", examScheduleService.findAll());
        return Result.success(map);
    }

    /**
     * 获取新增考试安排所需数据（课程列表和教师列表）
     */
    @GetMapping("/toAddExamSchedule")
    public Result<Map<String, Object>> toAddExamSchedule(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("courseList", courseService.selectAllCourse());
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    /**
     * 提交新增考试安排
     */
    @PostMapping("/addExamSchedule")
    public Result<Map<String, Object>> addExamSchedule(ExamSchedule examSchedule, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        examScheduleService.add(examSchedule);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增考试安排成功");
        return Result.success(map);
    }

    /**
     * 获取考试安排信息（编辑回显）
     */
    @GetMapping("/toEditExamSchedule")
    public Result<Map<String, Object>> toEditExamSchedule(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("examSchedule", examScheduleService.findById(id));
        map.put("courseList", courseService.selectAllCourse());
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    /**
     * 提交编辑考试安排
     */
    @PostMapping("/updateExamSchedule")
    public Result<Map<String, Object>> updateExamSchedule(ExamSchedule examSchedule, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        examScheduleService.update(examSchedule);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    /**
     * 删除考试安排
     */
    @GetMapping("/deleteExamSchedule")
    public Result<Map<String, Object>> deleteExamSchedule(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        examScheduleService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    /**
     * 批量删除考试安排
     */
    @PostMapping("/batchDeleteExamSchedule")
    public Result<Map<String, Object>> batchDeleteExamSchedule(@RequestParam("ids") List<Integer> ids, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        examScheduleService.deleteBatch(ids);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批量删除成功");
        return Result.success(map);
    }

    /**
     * 批量导出考试安排为CSV文件
     */
    @GetMapping("/exportExamSchedule")
    public void exportExamSchedule(HttpServletResponse response, HttpServletRequest request) {
        try {
            Integer userId = JwtUtil.getCurrentUserId(request);
            if (userId == null) {
                response.setStatus(401);
                return;
            }
            List<ExamSchedule> list = examScheduleService.findAll();

            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=exam_schedule.csv");
            response.getWriter().write('\ufeff');
            response.getWriter().write("序号,课程编号,课程名称,考试日期,考试时间,考场,监考教师,备注\n");

            int index = 1;
            for (ExamSchedule es : list) {
                response.getWriter().write(String.format("%d,%s,%s,%s,%s,%s,%s,%s\n",
                    index++,
                    es.getCourseNo() != null ? es.getCourseNo() : "",
                    es.getCourseName() != null ? es.getCourseName() : "",
                    es.getExamDate() != null ? es.getExamDate() : "",
                    es.getExamTime() != null ? es.getExamTime() : "",
                    es.getClassroom() != null ? es.getClassroom() : "",
                    es.getInvigilatorName() != null ? es.getInvigilatorName() : "",
                    es.getRemark() != null ? es.getRemark().replace(",", "，") : ""
                ));
            }
            response.getWriter().flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 根据考试日期查询考试安排
     */
    @GetMapping("/examScheduleByDate")
    public Result<Map<String, Object>> examScheduleByDate(String examDate, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        List<ExamSchedule> list;
        if (examDate != null && !examDate.trim().isEmpty()) {
            list = examScheduleService.findByExamDate(examDate);
        } else {
            list = examScheduleService.findAll();
        }
        Map<String, Object> map = new HashMap<>();
        map.put("examScheduleList", list);
        map.put("examDate", examDate);
        return Result.success(map);
    }

    // ==================== 公告管理接口 ====================

    /**
     * 公告列表
     */
    @GetMapping("/announcementList")
    public Result<Map<String, Object>> announcementList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", announcementService.findAll());
        return Result.success(map);
    }

    /**
     * 条件查询公告列表
     */
    @GetMapping("/announcementSearch")
    public Result<Map<String, Object>> announcementSearch(@RequestParam(required = false) Integer categoryId,
                                                          @RequestParam(required = false) Integer status,
                                                          @RequestParam(required = false) String keyword,
                                                          HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList",
            announcementService.findByCondition(categoryId, status, keyword));
        map.put("categoryId", categoryId);
        map.put("status", status);
        map.put("keyword", keyword);
        map.put("categoryList", announcementCategoryService.findAll());
        return Result.success(map);
    }

    /**
     * 获取新增公告所需数据（分类列表和课程列表）
     */
    @GetMapping("/toAddAnnouncement")
    public Result<Map<String, Object>> toAddAnnouncement(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("categoryList", announcementCategoryService.findAll());
        map.put("courseList", courseService.selectAllCourse());
        return Result.success(map);
    }

    /**
     * 提交新增公告
     */
    @PostMapping("/addAnnouncement")
    public Result<Map<String, Object>> addAnnouncement(Announcement announcement, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcement.setPublisherId(userId);
        announcement.setPublisherRole("admin");
        announcementService.add(announcement);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增公告成功");
        return Result.success(map);
    }

    /**
     * 获取公告信息（编辑回显）
     */
    @GetMapping("/toEditAnnouncement")
    public Result<Map<String, Object>> toEditAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcement", announcementService.findById(id));
        map.put("categoryList", announcementCategoryService.findAll());
        map.put("courseList", courseService.selectAllCourse());
        return Result.success(map);
    }

    /**
     * 提交编辑公告
     */
    @PostMapping("/updateAnnouncement")
    public Result<Map<String, Object>> updateAnnouncement(Announcement announcement, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.update(announcement);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    /**
     * 删除公告
     */
    @GetMapping("/deleteAnnouncement")
    public Result<Map<String, Object>> deleteAnnouncement(Integer id, HttpServletRequest request) {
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
     * 批量删除公告
     */
    @PostMapping("/batchDeleteAnnouncement")
    public Result<Map<String, Object>> batchDeleteAnnouncement(@RequestParam("ids") List<Integer> ids, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.deleteBatch(ids);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "批量删除成功");
        return Result.success(map);
    }

    /**
     * 设置公告置顶
     */
    @GetMapping("/topAnnouncement")
    public Result<Map<String, Object>> topAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.toggleTop(id, 1);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "置顶成功");
        return Result.success(map);
    }

    /**
     * 取消公告置顶
     */
    @GetMapping("/cancelTopAnnouncement")
    public Result<Map<String, Object>> cancelTopAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.toggleTop(id, 0);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "取消置顶成功");
        return Result.success(map);
    }

    /**
     * 下架公告
     */
    @GetMapping("/offlineAnnouncement")
    public Result<Map<String, Object>> offlineAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.offline(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "下架成功");
        return Result.success(map);
    }

    /**
     * 上架公告
     */
    @GetMapping("/onlineAnnouncement")
    public Result<Map<String, Object>> onlineAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.online(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "上架成功");
        return Result.success(map);
    }

    /**
     * 审核列表
     */
    @GetMapping("/announcementReviewList")
    public Result<Map<String, Object>> announcementReviewList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcementList", announcementService.findPendingReview());
        return Result.success(map);
    }

    /**
     * 审核通过公告
     */
    @GetMapping("/approveAnnouncement")
    public Result<Map<String, Object>> approveAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.approve(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "审核通过");
        return Result.success(map);
    }

    /**
     * 获取公告信息（审核驳回回显）
     */
    @GetMapping("/toRejectAnnouncement")
    public Result<Map<String, Object>> toRejectAnnouncement(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("announcement", announcementService.findById(id));
        return Result.success(map);
    }

    /**
     * 提交审核驳回
     */
    @PostMapping("/rejectAnnouncement")
    public Result<Map<String, Object>> rejectAnnouncement(Integer id, String rejectReason, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementService.reject(id, rejectReason);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "已驳回");
        return Result.success(map);
    }

    // ==================== 公告分类管理接口 ====================

    /**
     * 公告分类列表
     */
    @GetMapping("/announcementCategoryList")
    public Result<Map<String, Object>> announcementCategoryList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("categoryList", announcementCategoryService.findAll());
        return Result.success(map);
    }

    /**
     * 提交新增公告分类
     */
    @PostMapping("/addAnnouncementCategory")
    public Result<Map<String, Object>> addAnnouncementCategory(AnnouncementCategory category, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementCategoryService.add(category);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增分类成功");
        return Result.success(map);
    }

    /**
     * 获取公告分类信息（编辑回显）
     */
    @GetMapping("/toEditAnnouncementCategory")
    public Result<Map<String, Object>> toEditAnnouncementCategory(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("category", announcementCategoryService.findById(id));
        return Result.success(map);
    }

    /**
     * 提交编辑公告分类
     */
    @PostMapping("/updateAnnouncementCategory")
    public Result<Map<String, Object>> updateAnnouncementCategory(AnnouncementCategory category, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementCategoryService.update(category);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    /**
     * 删除公告分类
     */
    @GetMapping("/deleteAnnouncementCategory")
    public Result<Map<String, Object>> deleteAnnouncementCategory(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        announcementCategoryService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    /**
     * 切换公告分类状态
     */
    @GetMapping("/toggleAnnouncementCategoryStatus")
    public Result<Map<String, Object>> toggleAnnouncementCategoryStatus(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        AnnouncementCategory category = announcementCategoryService.findById(id);
        category.setStatus(category.getStatus() == 1 ? 0 : 1);
        announcementCategoryService.update(category);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "状态切换成功");
        return Result.success(map);
    }

    // ============ 院系管理 ============
    @GetMapping("/departmentList")
    public Result<Map<String, Object>> departmentList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("deptList", departmentService.findAll());
        return Result.success(map);
    }

    @PostMapping("/addDepartment")
    public Result<Map<String, Object>> addDepartment(Department department, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Admin admin = adminService.findById(userId);
        department.setStatus(1);
        departmentService.add(department);
        SystemLog log = new SystemLog();
        log.setType("操作");
        log.setUsername(admin != null ? admin.getUsername() : null);
        log.setRole("admin");
        log.setAction("新增院系：" + department.getName());
        log.setStatus(1);
        systemLogService.add(log);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增院系成功");
        return Result.success(map);
    }

    /**
     * 获取院系信息（编辑回显）
     */
    @GetMapping("/toEditDepartment")
    public Result<Map<String, Object>> toEditDepartment(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("department", departmentService.findById(id));
        return Result.success(map);
    }

    @PostMapping("/updateDepartment")
    public Result<Map<String, Object>> updateDepartment(Department department, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        departmentService.update(department);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    @GetMapping("/deleteDepartment")
    public Result<Map<String, Object>> deleteDepartment(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        departmentService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    // ============ 专业管理 ============
    @GetMapping("/majorList")
    public Result<Map<String, Object>> majorList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("majorList", majorService.findAll());
        map.put("deptList", departmentService.findAll());
        return Result.success(map);
    }

    /**
     * 获取新增专业所需数据（院系列表）
     */
    @GetMapping("/toAddMajor")
    public Result<Map<String, Object>> toAddMajor(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("deptList", departmentService.findAll());
        return Result.success(map);
    }

    @PostMapping("/addMajor")
    public Result<Map<String, Object>> addMajor(Major major, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        major.setStatus(1);
        majorService.add(major);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增专业成功");
        return Result.success(map);
    }

    /**
     * 获取专业信息（编辑回显）
     */
    @GetMapping("/toEditMajor")
    public Result<Map<String, Object>> toEditMajor(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("major", majorService.findById(id));
        map.put("deptList", departmentService.findAll());
        return Result.success(map);
    }

    @PostMapping("/updateMajor")
    public Result<Map<String, Object>> updateMajor(Major major, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        majorService.update(major);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    @GetMapping("/deleteMajor")
    public Result<Map<String, Object>> deleteMajor(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        majorService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    // ============ 班级管理 ============
    @GetMapping("/classList")
    public Result<Map<String, Object>> classList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("classList", classInfoService.findAll());
        map.put("majorList", majorService.findAll());
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    /**
     * 获取新增班级所需数据（院系、专业、教师列表）
     */
    @GetMapping("/toAddClass")
    public Result<Map<String, Object>> toAddClass(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("deptList", departmentService.findAll());
        map.put("majorList", majorService.findAll());
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    @PostMapping("/addClass")
    public Result<Map<String, Object>> addClass(ClassInfo classInfo, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (classInfo.getMajorId() != null) {
            Major major = majorService.findById(classInfo.getMajorId());
            if (major != null) classInfo.setDepartmentId(major.getDepartmentId());
        }
        classInfo.setStatus(1);
        if (classInfo.getStudentCount() == null) classInfo.setStudentCount(0);
        classInfoService.add(classInfo);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "新增班级成功");
        return Result.success(map);
    }

    /**
     * 获取班级信息（编辑回显）
     */
    @GetMapping("/toEditClass")
    public Result<Map<String, Object>> toEditClass(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("classInfo", classInfoService.findById(id));
        map.put("deptList", departmentService.findAll());
        map.put("majorList", majorService.findAll());
        map.put("teacherList", teacherService.findAll());
        return Result.success(map);
    }

    @PostMapping("/updateClass")
    public Result<Map<String, Object>> updateClass(ClassInfo classInfo, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (classInfo.getMajorId() != null) {
            Major major = majorService.findById(classInfo.getMajorId());
            if (major != null) classInfo.setDepartmentId(major.getDepartmentId());
        }
        classInfoService.update(classInfo);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "更新成功");
        return Result.success(map);
    }

    @GetMapping("/deleteClass")
    public Result<Map<String, Object>> deleteClass(Integer id, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        classInfoService.delete(id);
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "删除成功");
        return Result.success(map);
    }

    // ============ 数据统计 ============
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        int totalStudents = studentService.findAll().size();
        int totalTeachers = teacherService.findAll().size();
        int totalCourses = courseService.selectAllCourse().size();
        int stuWithCourse = studentCourseMapper.countDistinctStudents();
        double selectionRate = totalStudents > 0 ? Math.round(stuWithCourse * 10000.0 / totalStudents) / 100.0 : 0;
        Map<String, Object> map = new HashMap<>();
        map.put("studentCount", totalStudents);
        map.put("teacherCount", totalTeachers);
        map.put("courseCount", totalCourses);
        map.put("selectionRate", selectionRate);
        return Result.success(map);
    }

    // ============ 系统日志 ============
    @GetMapping("/systemLogList")
    public Result<Map<String, Object>> systemLogList(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("logList", systemLogService.findAll());
        return Result.success(map);
    }

    @GetMapping("/cleanSystemLog")
    public Result<Map<String, Object>> cleanSystemLog(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        systemLogService.cleanAll();
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "日志已清空");
        return Result.success(map);
    }

    // ============ 系统设置 ============
    @GetMapping("/systemSettings")
    public Result<Map<String, Object>> systemSettings(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("config", systemConfigService.getConfig());
        return Result.success(map);
    }

    @PostMapping("/saveSystemSettings")
    public Result<Map<String, Object>> saveSystemSettings(SystemConfig config, HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        if (config.getId() != null) {
            systemConfigService.update(config);
        } else {
            systemConfigService.add(config);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("msg", "保存成功");
        return Result.success(map);
    }

    // ==================== 流量统计 ====================

    @GetMapping("/visitStats")
    public Result<Map<String, Object>> visitStats(HttpServletRequest request) {
        Integer userId = JwtUtil.getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("totalVisits", visitLogMapper.getTotalVisits());
        map.put("todayVisits", visitLogMapper.getTodayVisits());
        map.put("weekVisits", visitLogMapper.getWeekVisits());
        map.put("monthVisits", visitLogMapper.getMonthVisits());
        map.put("yearVisits", visitLogMapper.getYearVisits());
        map.put("hourlyStats", visitLogMapper.getTodayHourlyStats());

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate monthAgo = today.minusDays(29);
        map.put("dailyStats", visitLogMapper.getDailyStats(
                monthAgo.toString(), today.toString()));

        String thisMonth = today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        String yearAgoMonth = today.minusMonths(11).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        map.put("monthlyStats", visitLogMapper.getMonthlyStats(yearAgoMonth, thisMonth));
        map.put("yearlyStats", visitLogMapper.getYearlyStats());

        return Result.success(map);
    }

    @GetMapping("/userVisitLog")
    public Result<Map<String, Object>> userVisitLog(@RequestParam(required = false) String userId,
                                                    @RequestParam(required = false) String role,
                                                    HttpServletRequest request) {
        Integer adminId = JwtUtil.getCurrentUserId(request);
        if (adminId == null) {
            return Result.fail(401, "未登录，请前往登录");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("searchUserId", userId);
        map.put("searchRole", role);
        if (userId != null && !userId.isEmpty() && role != null && !role.isEmpty()) {
            map.put("visitLogs", visitLogMapper.findByUserIdAndRole(userId, role));
        } else {
            map.put("visitLogs", null);
        }
        return Result.success(map);
    }
}
