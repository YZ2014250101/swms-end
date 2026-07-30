package com.itheima.swms_web.service.impl;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.entity.StudentCourse;
import com.itheima.swms_web.mapper.CourseMapper;
import com.itheima.swms_web.mapper.ScheduleMapper;
import com.itheima.swms_web.mapper.StudentCourseMapper;
import com.itheima.swms_web.service.SystemConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.itheima.swms_web.service.CourseService;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * 课程服务实现类
 * 实现课程管理、选课、退选等业务逻辑
 */
@Service
public class CourseServiceImpl implements CourseService{
    
    // 课程数据访问对象
    @Resource
    private CourseMapper courseMapper;
    // 选课记录数据访问对象
    @Resource
    private StudentCourseMapper scMapper;
    // 排课数据访问对象
    @Resource
    private ScheduleMapper scheduleMapper;
    // 系统配置服务（用于获取选课总开关状态）
    @Resource
    private SystemConfigService systemConfigService;

    /**
     * 学生选课
     * @param studentId 学生id
     * @param courseId 课程id
     * @return 0失败 1成功 2人数已满 3重复选课 4课程未开放 5总开关关闭 6不在选课时间段内
     */

    @Override
    public List<Course> selectAllCourse() {
        return courseMapper.selectAllCourse();
    }


    @Override
    public int selectCourse(Integer studentId, Integer courseId) {
        // 1. 判断选课总开关是否开启
        if(!systemConfigService.getGlobalSelectable()){
            return 5;
        }
        // 2. 判断当前是否在选课时间段内
        if(!systemConfigService.isInSelectTimeRange()){
            return 6;
        }
        // 3. 查询课程信息
        Course course = courseMapper.selectCourseById(courseId);
        if(course == null){
            return 0;
        }
        // 4. 判断课程是否开放选课
        if(course.getSelectable() == null || course.getSelectable() != 1){
            return 4;
        }
        // 5. 判断是否已经选过
        StudentCourse exist = scMapper.findByStuAndCourse(studentId,courseId);
        if(exist != null){
            return 3;
        }
        // 6. 判断人数是否已满
        if(course.getSelectedNum() >= course.getMaxNum()){
            return 2;
        }
        // 7. 插入选课记录
        StudentCourse sc = new StudentCourse();
        sc.setStudentId(studentId);
        sc.setCourseId(courseId);
        scMapper.insert(sc);
        // 8. 选课人数+1
        courseMapper.incSelectedNum(courseId);
        return 1;
    }

    @Override
    public Course selectCourseById(Integer courseId){
        return courseMapper.selectCourseById(courseId);
    }


    @Override
        public List<Course> getSelectedCourseByStudentId(Integer studentId){
        return scMapper.selectSelectedCourseByStudentId(studentId);
        }


    /**
     * 学生退选课程
     */
    @Override
    public int dropCourse(Integer studentId, Integer courseId) {
        StudentCourse exist = scMapper.findByStuAndCourse(studentId,courseId);
        if(exist == null){
            return 0;
        }
        scMapper.deleteByStuAndCourse(studentId,courseId);
        courseMapper.decSelectedNum(courseId);
        return 1;
    }

    @Override
    public void incSelectedNum(Integer courseId){
        courseMapper.incSelectedNum(courseId);
    }

    @Override
    public void decSelectedNum(Integer courseId){
        courseMapper.decSelectedNum(courseId);
    }

    @Override
    public void updateSelectable(Integer id, Integer selectable){
        courseMapper.updateSelectable(id, selectable);
    }

    /**
     * 新增课程（包含排课信息）
     * 使用@Transactional保证事务一致性，课程和排课记录要么同时成功要么同时失败
     * @param course 课程对象，包含课程基本信息
     * @param schedules 排课信息列表，支持一门课程多个时间段排课
     */
    @Override
    @Transactional
    public void addCourse(Course course, List<Schedule> schedules) {
        // 1. 插入课程信息，insertCourse配置了useGeneratedKeys=true，插入后course.getId()可获取自增ID
        courseMapper.insertCourse(course);
        
        // 2. 遍历排课记录，设置课程ID后逐条插入
        // 此时course.getId()已被MyBatis自动回填为刚插入的课程ID
        for (Schedule schedule : schedules) {
            schedule.setCourseId(course.getId());
            scheduleMapper.insertSchedule(schedule);
        }
    }

    /**
     * 更新课程考试时间
     * @param id 课程ID
     * @param examStartTime 考试开始时间
     * @param examEndTime 考试结束时间
     */
    @Override
    public void updateExamTime(Integer id, String examStartTime, String examEndTime) {
        courseMapper.updateExamTime(id, examStartTime, examEndTime);
    }

    /**
     * 根据ID查询课程（别名方法）
     * @param id 课程ID
     * @return 课程对象
     */
    @Override
    public Course findById(Integer id) {
        return courseMapper.selectCourseById(id);
    }
}