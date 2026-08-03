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

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.dao.DuplicateKeyException;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import com.itheima.swms_web.entity.Admin;

import java.util.List;



@Controller
@RequestMapping("/admin")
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


    // 管理员个人信息页
    @GetMapping("/myInfo")
    public String myInfo(HttpSession session, Model model){
        Admin admin = (Admin) session.getAttribute("loginUser");
        model.addAttribute("admin", admin);
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "admin/myInfo";
    }

    // 学生列表
    @GetMapping("/studentList")
    public String list(Model model){
        model.addAttribute("stuList", studentService.findAll());
        return "admin/studentList";
    }
    // 教师列表
    @GetMapping("/teacherList")
    public String teacherList(Model model){
        model.addAttribute("teaList", teacherService.findAll());
        return "admin/teacherList";
    }

    // 课程列表（管理员管理）
    @GetMapping("/courseList")
    public String courseList(Model model){
        model.addAttribute("courseList", courseService.selectAllCourse());
        model.addAttribute("globalSelectable", systemConfigService.getGlobalSelectable());
        // 添加选课时间段信息到模型
        model.addAttribute("selectStartTime", systemConfigService.getSelectStartTime());
        model.addAttribute("selectEndTime", systemConfigService.getSelectEndTime());
        return "admin/courseList";
    }

    // 切换课程选课开关
    @GetMapping("/toggleSelectable")
    public String toggleSelectable(Integer id, Integer selectable){
        courseService.updateSelectable(id, selectable);
        return "redirect:/admin/courseList";
    }

    // 切换选课总开关
    @GetMapping("/toggleGlobalSelectable")
    public String toggleGlobalSelectable(Integer enabled){
        systemConfigService.setGlobalSelectable(enabled == 1);
        return "redirect:/admin/courseList";
    }

    /**
     * 跳转设置选课时间段页面
     * @param model 数据模型
     * @return 设置选课时间段页面模板路径
     */
    @GetMapping("/toSetSelectTime")
    public String toSetSelectTime(Model model){
        // 获取当前选课时间段配置
        model.addAttribute("startTime", systemConfigService.getSelectStartTime());
        model.addAttribute("endTime", systemConfigService.getSelectEndTime());
        return "admin/selectTimeConfig";
    }

    /**
     * 提交设置选课时间段请求
     * @param startTime 选课开始时间，格式：yyyy-MM-dd HH:mm:ss
     * @param endTime 选课结束时间，格式：yyyy-MM-dd HH:mm:ss
     * @return 重定向到课程列表页面
     */
    @PostMapping("/setSelectTime")
    public String setSelectTime(
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime
    ){
        // 去除可能的空格
        startTime = startTime.trim();
        endTime = endTime.trim();
        
        // 如果清空，则设置为空字符串表示不限制时间段
        systemConfigService.setSelectTimeRange(startTime, endTime);
        
        return "redirect:/admin/courseList";
    }

    /**
     * 清空选课时间段设置
     * 表示不限制选课时间段，只由总开关控制
     * @return 重定向到课程列表页面
     */
    @GetMapping("/clearSelectTime")
    public String clearSelectTime(){
        // 设置为空字符串表示不限制时间段
        systemConfigService.setSelectTimeRange("", "");
        return "redirect:/admin/courseList";
    }

    /**
     * 跳转新增课程页面
     * 加载教师列表供下拉选择
     * @param model 数据模型
     * @return 新增课程页面模板路径
     */
    @GetMapping("/toAddCourse")
    public String toAddCourse(@RequestParam(value = "error", required = false) String error, Model model){
        // 查询所有教师，供页面下拉选择
        model.addAttribute("teacherList", teacherService.findAll());
        if ("1".equals(error)) {
            model.addAttribute("errorMsg", "课程编号格式错误，需为6位数字：YY+S+XXX（如251001，25=2025年，1=第一学期，001=序号）");
        }
        return "admin/addCourse";
    }

    /**
     * 校验课程编号格式
     * 格式规则：YY{1|2}XXX，共6位数字
     *   - 前两位为年份（如25代表2025年）
     *   - 第三位为学期（1第一学期，2第二学期）
     *   - 后三位为课程序号（001-999）
     * 示例：251001 表示2025年第一学期第001号课程
     * @param courseNo 课程编号
     * @return true格式正确 false格式错误
     */
    private boolean isValidCourseNo(String courseNo) {
        return courseNo != null && courseNo.matches("^\\d{2}[12]\\d{3}$");
    }

    /**
     * 提交新增课程请求
     * 接收页面表单参数，创建课程对象和排课对象，调用服务层保存
     * @param courseNo 课程编号
     * @param courseName 课程名称
     * @param teacherId 授课教师ID
     * @param credit 学分
     * @param maxNum 最大选课人数
     * @param weekDay 星期几（1-7）
     * @param startSection 开始节次
     * @param endSection 结束节次
     * @param classroom 教室
     * @param weekRange 周数范围（如"1-16"）
     * @return 重定向到课程列表页面
     */
    @PostMapping("/addCourse")
    public String addCourse(
            @RequestParam("courseNo") String courseNo,
            @RequestParam("courseName") String courseName,
            @RequestParam("teacherId") Integer teacherId,
            @RequestParam("credit") Integer credit,
            @RequestParam("maxNum") Integer maxNum,
            @RequestParam("weekDay") Integer weekDay,
            @RequestParam("startSection") Integer startSection,
            @RequestParam("endSection") Integer endSection,
            @RequestParam("classroom") String classroom,
            @RequestParam("weekRange") String weekRange
    ){
        // 0. 校验课程编号格式：YY{1|2}XXX（如251001）
        if (!isValidCourseNo(courseNo)) {
            // 格式不正确，重定向回新增页面并提示错误
            return "redirect:/admin/toAddCourse?error=1";
        }

        // 1. 创建课程对象并设置基本信息
        Course course = new Course();
        course.setCourseNo(courseNo);
        course.setCourseName(courseName);
        course.setTeacherId(teacherId);
        course.setCredit(credit);
        course.setMaxNum(maxNum);
        
        // 2. 创建排课对象并设置排课信息
        Schedule schedule = new Schedule();
        schedule.setWeekDay(weekDay);
        schedule.setStartSection(startSection);
        schedule.setEndSection(endSection);
        schedule.setClassroom(classroom);
        schedule.setWeekRange(weekRange);
        
        // 3. 调用服务层保存课程和排课信息（使用Arrays.asList将单个排课对象转为列表）
        courseService.addCourse(course, java.util.Arrays.asList(schedule));
        
        // 4. 保存成功后重定向到课程列表页面
        return "redirect:/admin/courseList";
    }

    /**
     * 跳转到设置考试时间页面
     * 管理员可以为每门课单独设置考试时间
     * @param id 课程ID
     * @param model 数据模型
     * @return 设置考试时间页面模板路径
     */
    @GetMapping("/toSetExamTime")
    public String toSetExamTime(@RequestParam("id") Integer id, Model model){
        // 根据ID查询课程信息
        Course course = courseService.findById(id);
        model.addAttribute("course", course);
        return "admin/setExamTime";
    }

    /**
     * 保存课程考试时间
     * @param id 课程ID
     * @param examStartTime 考试开始时间
     * @param examEndTime 考试结束时间
     * @return 重定向到课程列表页面
     */
    @PostMapping("/saveExamTime")
    public String saveExamTime(
            @RequestParam("id") Integer id,
            @RequestParam("examStartTime") String examStartTime,
            @RequestParam("examEndTime") String examEndTime
    ){
        // 去除可能的空格
        examStartTime = examStartTime.trim();
        examEndTime = examEndTime.trim();
        
        // 更新课程的考试时间
        courseService.updateExamTime(id, examStartTime, examEndTime);
        
        return "redirect:/admin/courseList";
    }

    
    /**
     * 跳转新增学生页面
     * @return 新增学生页面模板路径
     */
    @GetMapping("/toAdd")
    public String toAdd(){
        return "admin/addStudent";
    }

    /**
     * 提交新增学生请求
     * @param student 学生对象
     * @return 重定向到学生列表页面
     */
    @PostMapping("/addStudent")
    public String add(Student student){
        adminService.addStudent(student);
        return "redirect:/admin/studentList";
    }

    /**
     * 跳转新增教师页面
     * @return 新增教师页面模板路径
     */
    @GetMapping("/toAddTea")
    public String toAddTea(){
        return "admin/addTeacher";
    }

    /**
     * 提交新增教师请求
     * 接收页面表单参数，创建教师对象，调用服务层保存
     * @param teacherId 教师工号
     * @param username 登录账号
     * @param password 登录密码
     * @param name 教师姓名
     * @param age 年龄
     * @param gender 性别
     * @param department 所属院系
     * @param title 职称
     * @return 重定向到教师列表页面
     */
    @PostMapping("/addTeacher")
    public String addTeacher(
            @RequestParam("teacherId") String teacherId,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("name") String name,
            @RequestParam("age") Integer age,
            @RequestParam("gender") String gender,
            @RequestParam("department") String department,
            @RequestParam("title") String title
    ){
        // 创建教师对象并设置属性
        Teacher teacher = new Teacher();
        teacher.setTeacherId(teacherId);
        teacher.setUsername(username);
        teacher.setPassword(password);
        teacher.setName(name);
        teacher.setAge(age);
        teacher.setGender(gender);
        teacher.setDepartment(department);
        teacher.setTitle(title);
        
        // 调用服务层保存教师信息
        teacherService.add(teacher);
        
        // 保存成功后重定向到教师列表页面
        return "redirect:/admin/teacherList";
    }

    // 跳转编辑学生页面（回显数据）
    @GetMapping("/toEdit")
    public String toEdit(Integer id, Model model){
        Student stu = studentService.findById(id);
        model.addAttribute("stu", stu);
        return "admin/editStudent";
    }
    // 跳转编辑教师页面（回显数据）
    @GetMapping("/toEditTea")
    public String toEditTea(Integer id, Model model){
        Teacher tea = teacherService.findById(id);
        model.addAttribute("tea", tea);
        return "admin/editTeacher";
    }
    // 提交学生编辑更新
    @PostMapping("/update")
    public String update(Student student){
        studentService.update(student);
        return "redirect:/admin/studentList";
    }
    // 提交教师编辑更新
    @PostMapping("/updateTea")
    public String updateTea(Teacher teacher){
        teacherService.update(teacher);
        return "redirect:/admin/studentList";
    }
    //启用/禁用学生账号
    @GetMapping("/updateStuStatus")
    public String updateStuStatus(Integer id, Integer status){
        studentService.updateStuStatus(id, status);
        return "redirect:/admin/studentList";
    }
    //启用/禁用教师账号
    @GetMapping("/updateTeaStatus")
    public String updateTeaStatus(Integer id, Integer status){
        teacherService.updateTeaStatus(id, status);
        return "redirect:/admin/teacherList";
    }
    //重置密码 统一学生初始密码 123456
    @GetMapping("/resetStuPwd")
    public String resetStuPwd(Integer id){
        studentService.resetStuPwd(id,"123456");
        return "redirect:/admin/studentList";
    }
    //重置密码 统一教师初始密码 123456
    @GetMapping("/resetTeaPwd")
    public String resetTeaPwd(Integer id){
        teacherService.resetTeaPwd(id,"123456");
        return "redirect:/admin/teacherList";
    }
    // 删除
    @GetMapping("/delete")
    public String delete(Integer id){
        studentService.delete(id);
        return "redirect:/admin/studentList";
    }

    // 跳转到批量导入学生页面
    @GetMapping("/toImportStudent")
    public String toImportStudent(){
        return "admin/importStudent";
    }

    // 执行导入
    @PostMapping("/importStudent")
    public String importStudent(
            @RequestParam("file") MultipartFile file,
            Model model
    ){
        try {
            int count = studentService.importExcel(file);
            model.addAttribute("msg","导入成功！共新增"+count+"条学生数据");
        }catch (DuplicateKeyException e){
            model.addAttribute("msg","导入失败：Excel内存在数据库已存在的学号，请勿重复导入！");
        }catch (Exception e){
            e.printStackTrace();
            model.addAttribute("msg","导入失败："+e.getMessage());
        }
        return "admin/importStudent";
    }

    // 修改密码页面
    @GetMapping("/changePassword")
    public String changePassword(Model model, HttpSession session){
        String msg = (String) session.getAttribute("msg");
        if(msg != null){
            model.addAttribute("msg",msg);
            session.removeAttribute("msg");
        }
        return "admin/changePassword";
    }

    // 执行修改密码
    @PostMapping("/doChangePassword")
    public String doChangePassword(String oldPassword, String newPassword, HttpSession session, Model model){
        Admin admin = (Admin) session.getAttribute("loginUser");
        int res = adminService.changePassword(admin.getId(), oldPassword, newPassword);
        if(res == 1){
            session.setAttribute("msg","密码修改成功");
            return "redirect:/admin/myInfo";
        }else if(res == 2){
            model.addAttribute("msg","原密码错误");
            return "admin/changePassword";
        }else{
            model.addAttribute("msg","修改失败");
            return "admin/changePassword";
        }
    }

    // ==================== 学期管理接口 ====================

    /**
     * 学期列表页面
     * @param model 数据模型
     * @return 学期列表页面模板路径
     */
    @GetMapping("/semesterList")
    public String semesterList(Model model){
        model.addAttribute("semesterList", semesterService.findAll());
        model.addAttribute("currentSemester", semesterService.findCurrent());
        model.addAttribute("gradeInputSemester", semesterService.findGradeInputSemester());
        return "admin/semesterList";
    }

    /**
     * 开启/关闭指定学期的成绩录入功能
     * 同一时间只允许一个学期开启成绩录入
     * @param id 学期ID
     * @param enabled 0关闭 1开启
     * @return 重定向到学期列表页面
     */
    @GetMapping("/toggleGradeInput")
    public String toggleGradeInput(Integer id, Integer enabled){
        semesterService.setGradeInputEnabled(id, enabled);
        return "redirect:/admin/semesterList";
    }

    /**
     * 跳转新增学期页面
     * @return 新增学期页面模板路径
     */
    @GetMapping("/toAddSemester")
    public String toAddSemester(){
        return "admin/addSemester";
    }

    /**
     * 提交新增学期
     * @param semester 学期对象
     * @return 重定向到学期列表页面
     */
    @PostMapping("/addSemester")
    public String addSemester(Semester semester){
        semesterService.add(semester);
        return "redirect:/admin/semesterList";
    }

    /**
     * 跳转编辑学期页面
     * @param id 学期ID
     * @param model 数据模型
     * @return 编辑学期页面模板路径
     */
    @GetMapping("/toEditSemester")
    public String toEditSemester(Integer id, Model model){
        model.addAttribute("semester", semesterService.findById(id));
        return "admin/editSemester";
    }

    /**
     * 提交编辑学期
     * @param semester 学期对象
     * @return 重定向到学期列表页面
     */
    @PostMapping("/updateSemester")
    public String updateSemester(Semester semester){
        semesterService.update(semester);
        return "redirect:/admin/semesterList";
    }

    /**
     * 删除学期
     * @param id 学期ID
     * @return 重定向到学期列表页面
     */
    @GetMapping("/deleteSemester")
    public String deleteSemester(Integer id){
        semesterService.delete(id);
        return "redirect:/admin/semesterList";
    }

    /**
     * 设置当前学期
     * @param id 学期ID
     * @return 重定向到学期列表页面
     */
    @GetMapping("/setCurrentSemester")
    public String setCurrentSemester(Integer id){
        semesterService.setCurrent(id);
        return "redirect:/admin/semesterList";
    }

    /**
     * 更新学期状态
     * @param id 学期ID
     * @param status 状态：0开学 1期中 2期末 3放假
     * @return 重定向到学期列表页面
     */
    @GetMapping("/updateSemesterStatus")
    public String updateSemesterStatus(Integer id, Integer status){
        semesterService.updateStatus(id, status);
        return "redirect:/admin/semesterList";
    }

    // ==================== 考试安排管理接口 ====================

    /**
     * 考试安排列表页面
     * @param model 数据模型
     * @return 考试安排列表页面模板路径
     */
    @GetMapping("/examScheduleList")
    public String examScheduleList(Model model){
        model.addAttribute("examScheduleList", examScheduleService.findAll());
        return "admin/examScheduleList";
    }

    /**
     * 跳转新增考试安排页面
     * 加载课程列表和教师列表供下拉选择
     * @param model 数据模型
     * @return 新增考试安排页面模板路径
     */
    @GetMapping("/toAddExamSchedule")
    public String toAddExamSchedule(Model model){
        model.addAttribute("courseList", courseService.selectAllCourse());
        model.addAttribute("teacherList", teacherService.findAll());
        return "admin/addExamSchedule";
    }

    /**
     * 提交新增考试安排
     * @param examSchedule 考试安排对象
     * @return 重定向到考试安排列表页面
     */
    @PostMapping("/addExamSchedule")
    public String addExamSchedule(ExamSchedule examSchedule){
        examScheduleService.add(examSchedule);
        return "redirect:/admin/examScheduleList";
    }

    /**
     * 跳转编辑考试安排页面
     * @param id 考试安排ID
     * @param model 数据模型
     * @return 编辑考试安排页面模板路径
     */
    @GetMapping("/toEditExamSchedule")
    public String toEditExamSchedule(Integer id, Model model){
        model.addAttribute("examSchedule", examScheduleService.findById(id));
        model.addAttribute("courseList", courseService.selectAllCourse());
        model.addAttribute("teacherList", teacherService.findAll());
        return "admin/editExamSchedule";
    }

    /**
     * 提交编辑考试安排
     * @param examSchedule 考试安排对象
     * @return 重定向到考试安排列表页面
     */
    @PostMapping("/updateExamSchedule")
    public String updateExamSchedule(ExamSchedule examSchedule){
        examScheduleService.update(examSchedule);
        return "redirect:/admin/examScheduleList";
    }

    /**
     * 删除考试安排
     * @param id 考试安排ID
     * @return 重定向到考试安排列表页面
     */
    @GetMapping("/deleteExamSchedule")
    public String deleteExamSchedule(Integer id){
        examScheduleService.delete(id);
        return "redirect:/admin/examScheduleList";
    }

    /**
     * 批量删除考试安排
     * @param ids 考试安排ID列表
     * @return 重定向到考试安排列表页面
     */
    @PostMapping("/batchDeleteExamSchedule")
    public String batchDeleteExamSchedule(@RequestParam("ids") List<Integer> ids){
        examScheduleService.deleteBatch(ids);
        return "redirect:/admin/examScheduleList";
    }

    /**
     * 批量导出考试安排为CSV文件
     * @param response HTTP响应对象
     */
    @GetMapping("/exportExamSchedule")
    public void exportExamSchedule(HttpServletResponse response) {
        try {
            List<ExamSchedule> list = examScheduleService.findAll();
            
            // 设置响应头，下载CSV文件
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=exam_schedule.csv");
            
            // 写入BOM头，防止Excel打开乱码
            response.getWriter().write('\ufeff');
            
            // 写入CSV表头
            response.getWriter().write("序号,课程编号,课程名称,考试日期,考试时间,考场,监考教师,备注\n");
            
            // 写入数据行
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
     * @param examDate 考试日期
     * @param model 数据模型
     * @return 考试安排列表页面模板路径
     */
    @GetMapping("/examScheduleByDate")
    public String examScheduleByDate(String examDate, Model model){
        List<ExamSchedule> list;
        if (examDate != null && !examDate.trim().isEmpty()) {
            list = examScheduleService.findByExamDate(examDate);
        } else {
            list = examScheduleService.findAll();
        }
        model.addAttribute("examScheduleList", list);
        model.addAttribute("examDate", examDate);
        return "admin/examScheduleList";
    }

    // ==================== 公告管理接口 ====================

    /**
     * 公告列表页面
     * @param model 数据模型
     * @return 公告列表页面模板路径
     */
    @GetMapping("/announcementList")
    public String announcementList(Model model){
        model.addAttribute("announcementList", announcementService.findAll());
        return "admin/announcementList";
    }

    /**
     * 条件查询公告列表
     */
    @GetMapping("/announcementSearch")
    public String announcementSearch(@RequestParam(required = false) Integer categoryId,
                                     @RequestParam(required = false) Integer status,
                                     @RequestParam(required = false) String keyword,
                                     Model model){
        model.addAttribute("announcementList", 
            announcementService.findByCondition(categoryId, status, keyword));
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryList", announcementCategoryService.findAll());
        return "admin/announcementList";
    }

    /**
     * 跳转新增公告页面
     */
    @GetMapping("/toAddAnnouncement")
    public String toAddAnnouncement(Model model){
        model.addAttribute("categoryList", announcementCategoryService.findAll());
        model.addAttribute("courseList", courseService.selectAllCourse());
        return "admin/addAnnouncement";
    }

    /**
     * 提交新增公告
     */
    @PostMapping("/addAnnouncement")
    public String addAnnouncement(Announcement announcement, HttpSession session){
        Admin admin = (Admin) session.getAttribute("loginUser");
        announcement.setPublisherId(admin.getId());
        announcement.setPublisherRole("admin");
        announcementService.add(announcement);
        return "redirect:/admin/announcementList";
    }

    /**
     * 跳转编辑公告页面
     */
    @GetMapping("/toEditAnnouncement")
    public String toEditAnnouncement(Integer id, Model model){
        model.addAttribute("announcement", announcementService.findById(id));
        model.addAttribute("categoryList", announcementCategoryService.findAll());
        model.addAttribute("courseList", courseService.selectAllCourse());
        return "admin/editAnnouncement";
    }

    /**
     * 提交编辑公告
     */
    @PostMapping("/updateAnnouncement")
    public String updateAnnouncement(Announcement announcement){
        announcementService.update(announcement);
        return "redirect:/admin/announcementList";
    }

    /**
     * 删除公告
     */
    @GetMapping("/deleteAnnouncement")
    public String deleteAnnouncement(Integer id){
        announcementService.delete(id);
        return "redirect:/admin/announcementList";
    }

    /**
     * 批量删除公告
     */
    @PostMapping("/batchDeleteAnnouncement")
    public String batchDeleteAnnouncement(@RequestParam("ids") List<Integer> ids){
        announcementService.deleteBatch(ids);
        return "redirect:/admin/announcementList";
    }

    /**
     * 设置公告置顶
     */
    @GetMapping("/topAnnouncement")
    public String topAnnouncement(Integer id){
        announcementService.toggleTop(id, 1);
        return "redirect:/admin/announcementList";
    }

    /**
     * 取消公告置顶
     */
    @GetMapping("/cancelTopAnnouncement")
    public String cancelTopAnnouncement(Integer id){
        announcementService.toggleTop(id, 0);
        return "redirect:/admin/announcementList";
    }

    /**
     * 下架公告
     */
    @GetMapping("/offlineAnnouncement")
    public String offlineAnnouncement(Integer id){
        announcementService.offline(id);
        return "redirect:/admin/announcementList";
    }

    @GetMapping("/onlineAnnouncement")
    public String onlineAnnouncement(Integer id){
        announcementService.online(id);
        return "redirect:/admin/announcementList";
    }

    /**
     * 审核列表页面
     */
    @GetMapping("/announcementReviewList")
    public String announcementReviewList(Model model){
        model.addAttribute("announcementList", announcementService.findPendingReview());
        return "admin/announcementReviewList";
    }

    /**
     * 审核通过公告
     */
    @GetMapping("/approveAnnouncement")
    public String approveAnnouncement(Integer id){
        announcementService.approve(id);
        return "redirect:/admin/announcementReviewList";
    }

    /**
     * 审核驳回公告页面
     */
    @GetMapping("/toRejectAnnouncement")
    public String toRejectAnnouncement(Integer id, Model model){
        model.addAttribute("announcement", announcementService.findById(id));
        return "admin/rejectAnnouncement";
    }

    /**
     * 提交审核驳回
     */
    @PostMapping("/rejectAnnouncement")
    public String rejectAnnouncement(Integer id, String rejectReason){
        announcementService.reject(id, rejectReason);
        return "redirect:/admin/announcementReviewList";
    }

    // ==================== 公告分类管理接口 ====================

    /**
     * 公告分类列表页面
     */
    @GetMapping("/announcementCategoryList")
    public String announcementCategoryList(Model model){
        model.addAttribute("categoryList", announcementCategoryService.findAll());
        return "admin/announcementCategoryList";
    }

    /**
     * 跳转新增公告分类页面
     */
    @GetMapping("/toAddAnnouncementCategory")
    public String toAddAnnouncementCategory(){
        return "admin/addAnnouncementCategory";
    }

    /**
     * 提交新增公告分类
     */
    @PostMapping("/addAnnouncementCategory")
    public String addAnnouncementCategory(AnnouncementCategory category){
        announcementCategoryService.add(category);
        return "redirect:/admin/announcementCategoryList";
    }

    /**
     * 跳转编辑公告分类页面
     */
    @GetMapping("/toEditAnnouncementCategory")
    public String toEditAnnouncementCategory(Integer id, Model model){
        model.addAttribute("category", announcementCategoryService.findById(id));
        return "admin/editAnnouncementCategory";
    }

    /**
     * 提交编辑公告分类
     */
    @PostMapping("/updateAnnouncementCategory")
    public String updateAnnouncementCategory(AnnouncementCategory category){
        announcementCategoryService.update(category);
        return "redirect:/admin/announcementCategoryList";
    }

    /**
     * 删除公告分类
     */
    @GetMapping("/deleteAnnouncementCategory")
    public String deleteAnnouncementCategory(Integer id){
        announcementCategoryService.delete(id);
        return "redirect:/admin/announcementCategoryList";
    }

    /**
     * 切换公告分类状态
     */
    @GetMapping("/toggleAnnouncementCategoryStatus")
    public String toggleAnnouncementCategoryStatus(Integer id){
        AnnouncementCategory category = announcementCategoryService.findById(id);
        category.setStatus(category.getStatus() == 1 ? 0 : 1);
        announcementCategoryService.update(category);
        return "redirect:/admin/announcementCategoryList";
    }

    // ============ 院系管理 ============
    @GetMapping("/departmentList")
    public String departmentList(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("deptList", departmentService.findAll());
        return "admin/departmentList";
    }
    @GetMapping("/toAddDepartment")
    public String toAddDepartment(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        return "admin/departmentAdd";
    }
    @PostMapping("/addDepartment")
    public String addDepartment(Department department, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        department.setStatus(1);
        departmentService.add(department);
        SystemLog log = new SystemLog();
        log.setType("操作"); log.setUsername(admin.getUsername()); log.setRole("admin");
        log.setAction("新增院系：" + department.getName()); log.setStatus(1);
        systemLogService.add(log);
        return "redirect:/admin/departmentList";
    }
    @GetMapping("/toEditDepartment")
    public String toEditDepartment(Integer id, HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("department", departmentService.findById(id));
        return "admin/departmentEdit";
    }
    @PostMapping("/updateDepartment")
    public String updateDepartment(Department department, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        departmentService.update(department);
        return "redirect:/admin/departmentList";
    }
    @GetMapping("/deleteDepartment")
    public String deleteDepartment(Integer id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        departmentService.delete(id);
        return "redirect:/admin/departmentList";
    }

    // ============ 专业管理 ============
    @GetMapping("/majorList")
    public String majorList(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("majorList", majorService.findAll());
        model.addAttribute("deptList", departmentService.findAll());
        return "admin/majorList";
    }
    @GetMapping("/toAddMajor")
    public String toAddMajor(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("deptList", departmentService.findAll());
        return "admin/majorAdd";
    }
    @PostMapping("/addMajor")
    public String addMajor(Major major, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        major.setStatus(1);
        majorService.add(major);
        return "redirect:/admin/majorList";
    }
    @GetMapping("/toEditMajor")
    public String toEditMajor(Integer id, HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("major", majorService.findById(id));
        model.addAttribute("deptList", departmentService.findAll());
        return "admin/majorEdit";
    }
    @PostMapping("/updateMajor")
    public String updateMajor(Major major, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        majorService.update(major);
        return "redirect:/admin/majorList";
    }
    @GetMapping("/deleteMajor")
    public String deleteMajor(Integer id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        majorService.delete(id);
        return "redirect:/admin/majorList";
    }

    // ============ 班级管理 ============
    @GetMapping("/classList")
    public String classList(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("classList", classInfoService.findAll());
        model.addAttribute("majorList", majorService.findAll());
        model.addAttribute("teacherList", teacherService.findAll());
        return "admin/classList";
    }
    @GetMapping("/toAddClass")
    public String toAddClass(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("deptList", departmentService.findAll());
        model.addAttribute("majorList", majorService.findAll());
        model.addAttribute("teacherList", teacherService.findAll());
        return "admin/classAdd";
    }
    @PostMapping("/addClass")
    public String addClass(ClassInfo classInfo, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        if (classInfo.getMajorId() != null) {
            Major major = majorService.findById(classInfo.getMajorId());
            if (major != null) classInfo.setDepartmentId(major.getDepartmentId());
        }
        classInfo.setStatus(1);
        if (classInfo.getStudentCount() == null) classInfo.setStudentCount(0);
        classInfoService.add(classInfo);
        return "redirect:/admin/classList";
    }
    @GetMapping("/toEditClass")
    public String toEditClass(Integer id, HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("classInfo", classInfoService.findById(id));
        model.addAttribute("deptList", departmentService.findAll());
        model.addAttribute("majorList", majorService.findAll());
        model.addAttribute("teacherList", teacherService.findAll());
        return "admin/classEdit";
    }
    @PostMapping("/updateClass")
    public String updateClass(ClassInfo classInfo, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        if (classInfo.getMajorId() != null) {
            Major major = majorService.findById(classInfo.getMajorId());
            if (major != null) classInfo.setDepartmentId(major.getDepartmentId());
        }
        classInfoService.update(classInfo);
        return "redirect:/admin/classList";
    }
    @GetMapping("/deleteClass")
    public String deleteClass(Integer id, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        classInfoService.delete(id);
        return "redirect:/admin/classList";
    }

    // ============ 数据统计 ============
    @GetMapping("/statistics")
    public String statistics(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        int totalStudents = studentService.findAll().size();
        int totalTeachers = teacherService.findAll().size();
        int totalCourses = courseService.selectAllCourse().size();
        int stuWithCourse = studentCourseMapper.countDistinctStudents();
        double selectionRate = totalStudents > 0 ? Math.round(stuWithCourse * 10000.0 / totalStudents) / 100.0 : 0;
        model.addAttribute("studentCount", totalStudents);
        model.addAttribute("teacherCount", totalTeachers);
        model.addAttribute("courseCount", totalCourses);
        model.addAttribute("selectionRate", selectionRate);
        return "admin/statistics";
    }

    // ============ 系统日志 ============
    @GetMapping("/systemLogList")
    public String systemLogList(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("logList", systemLogService.findAll());
        return "admin/systemLogList";
    }
    @GetMapping("/cleanSystemLog")
    public String cleanSystemLog(HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        systemLogService.cleanAll();
        return "redirect:/admin/systemLogList";
    }

    // ============ 系统设置 ============
    @GetMapping("/systemSettings")
    public String systemSettings(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        model.addAttribute("config", systemConfigService.getConfig());
        return "admin/systemSettings";
    }
    @PostMapping("/saveSystemSettings")
    public String saveSystemSettings(SystemConfig config, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("loginUser");
        if (admin == null) return "redirect:/admin/login";
        if (config.getId() != null) {
            systemConfigService.update(config);
        } else {
            systemConfigService.add(config);
        }
        return "redirect:/admin/systemSettings";
    }

    // ==================== 流量统计 ====================

    @GetMapping("/visitStats")
    public String visitStats(Model model) {
        // 汇总数据
        model.addAttribute("totalVisits", visitLogMapper.getTotalVisits());
        model.addAttribute("todayVisits", visitLogMapper.getTodayVisits());
        model.addAttribute("weekVisits", visitLogMapper.getWeekVisits());
        model.addAttribute("monthVisits", visitLogMapper.getMonthVisits());
        model.addAttribute("yearVisits", visitLogMapper.getYearVisits());

        // 今日实时访问量（按小时）
        model.addAttribute("hourlyStats", visitLogMapper.getTodayHourlyStats());

        // 日访问量（最近30天）
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate monthAgo = today.minusDays(29);
        model.addAttribute("dailyStats", visitLogMapper.getDailyStats(
                monthAgo.toString(), today.toString()));

        // 月访问量（最近12个月）
        String thisMonth = today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        String yearAgoMonth = today.minusMonths(11).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        model.addAttribute("monthlyStats", visitLogMapper.getMonthlyStats(yearAgoMonth, thisMonth));

        // 年访问量
        model.addAttribute("yearlyStats", visitLogMapper.getYearlyStats());

        return "admin/visitStats";
    }

    @GetMapping("/userVisitLog")
    public String userVisitLog(@RequestParam(required = false) String userId,
                               @RequestParam(required = false) String role,
                               Model model) {
        model.addAttribute("searchUserId", userId);
        model.addAttribute("searchRole", role);
        if (userId != null && !userId.isEmpty() && role != null && !role.isEmpty()) {
            model.addAttribute("visitLogs", visitLogMapper.findByUserIdAndRole(userId, role));
        } else {
            model.addAttribute("visitLogs", null);
        }
        return "admin/userVisitLog";
    }
}
