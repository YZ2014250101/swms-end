package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 考勤数据访问接口
 */
@Mapper
public interface AttendanceMapper {

    /**
     * 根据课程ID查询考勤记录（教师端按课程查看）
     */
    List<Attendance> selectByCourseId(Integer courseId);

    /**
     * 根据课程ID和日期查询考勤记录
     */
    List<Attendance> selectByCourseAndDate(@Param("courseId") Integer courseId,
                                           @Param("attendanceDate") String attendanceDate);

    /**
     * 根据学生ID查询考勤记录（学生端查看）
     */
    List<Attendance> selectByStudentId(Integer studentId);

    /**
     * 根据学生ID和课程ID查询考勤记录
     */
    List<Attendance> selectByStudentAndCourse(@Param("studentId") Integer studentId,
                                               @Param("courseId") Integer courseId);

    /**
     * 根据课程ID查询考勤统计
     */
    Map<String, Object> selectCourseStats(Integer courseId);

    /**
     * 根据学生ID查询考勤统计
     */
    Map<String, Object> selectStudentStats(Integer studentId);

    /**
     * 根据ID查询考勤记录
     */
    Attendance selectById(Integer id);

    /**
     * 新增考勤记录
     */
    int insert(Attendance attendance);

    /**
     * 修改考勤记录
     */
    int update(Attendance attendance);

    /**
     * 批量新增考勤记录
     */
    int batchInsert(List<Attendance> list);

    /**
     * 删除考勤记录
     */
    int deleteById(Integer id);
}
