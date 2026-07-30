package com.itheima.swms_web.service;
import java.util.List;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Schedule;

/**
 * 课程服务接口
 * 提供课程管理、选课、退选等业务方法
 */
public interface CourseService {
    /**
     * 查询所有课程列表
     * @return 课程列表
     */
    public List<Course> selectAllCourse();
    
    /**
     * 学生选课
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @return 选课结果状态码：0失败 1成功 2人数已满 3重复选课 4课程未开放 5总开关关闭
     */
    public int selectCourse(Integer studentId, Integer courseId);
    
    /**
     * 根据ID查询课程信息
     * @param courseId 课程ID
     * @return 课程对象
     */
    public Course selectCourseById(Integer courseId);
    
    /**
     * 查询学生已选课程列表
     * @param studentId 学生ID
     * @return 已选课程列表
     */
    public List<Course> getSelectedCourseByStudentId(Integer studentId);
    
    /**
     * 学生退选课程
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @return 退选结果：0失败 1成功
     */
    public int dropCourse(Integer studentId, Integer courseId);
    
    /**
     * 增加课程选课人数（+1）
     * @param courseId 课程ID
     */
    public void incSelectedNum(Integer courseId);
    
    /**
     * 减少课程选课人数（-1）
     * @param courseId 课程ID
     */
    public void decSelectedNum(Integer courseId);
    
    /**
     * 更新课程选课开关状态
     * @param id 课程ID
     * @param selectable 选课开关状态：1开启 0关闭
     */
    public void updateSelectable(Integer id, Integer selectable);
    
    /**
     * 新增课程（包含排课信息）
     * @param course 课程对象
     * @param schedules 排课信息列表
     */
    public void addCourse(Course course, List<Schedule> schedules);
    
    /**
     * 更新课程考试时间
     * @param id 课程ID
     * @param examStartTime 考试开始时间
     * @param examEndTime 考试结束时间
     */
    public void updateExamTime(Integer id, String examStartTime, String examEndTime);
    
    /**
     * 根据ID查询课程（别名方法）
     * @param id 课程ID
     * @return 课程对象
     */
    public Course findById(Integer id);
}
