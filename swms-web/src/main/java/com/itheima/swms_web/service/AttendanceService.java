package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Attendance;
import java.util.List;
import java.util.Map;

/**
 * 考勤服务接口
 */
public interface AttendanceService {

    /**
     * 根据课程ID查询考勤记录
     */
    List<Attendance> findByCourseId(Integer courseId);

    /**
     * 根据课程ID和日期查询考勤记录
     */
    List<Attendance> findByCourseAndDate(Integer courseId, String attendanceDate);

    /**
     * 根据学生ID查询考勤记录
     */
    List<Attendance> findByStudentId(Integer studentId);

    /**
     * 根据学生ID和课程ID查询考勤记录
     */
    List<Attendance> findByStudentAndCourse(Integer studentId, Integer courseId);

    /**
     * 根据ID查询考勤记录
     */
    Attendance findById(Integer id);

    /**
     * 新增考勤记录
     */
    void add(Attendance attendance);

    /**
     * 修改考勤记录
     */
    void update(Attendance attendance);

    /**
     * 批量新增考勤记录
     */
    void batchAdd(List<Attendance> attendanceList);

    /**
     * 删除考勤记录
     */
    void delete(Integer id);

    /**
     * 查询课程考勤统计
     */
    Map<String, Object> getCourseStats(Integer courseId);

    /**
     * 查询学生考勤统计
     */
    Map<String, Object> getStudentStats(Integer studentId);

    /**
     * 获取考勤状态文本
     */
    String getStatusText(Integer status);

    /**
     * 获取考勤状态颜色
     */
    String getStatusColor(Integer status);
}
