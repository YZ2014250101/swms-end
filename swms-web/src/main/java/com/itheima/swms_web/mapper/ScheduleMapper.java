package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 排课数据访问接口
 */
@Mapper
public interface ScheduleMapper {

    /**
     * 根据学生ID查询所有已选课程的排课信息
     */
    List<Schedule> selectStudentSchedule(Integer studentId);

    /**
     * 根据课程ID查询排课信息
     */
    List<Schedule> selectByCourseId(Integer courseId);

    /**
     * 新增排课记录
     */
    void insertSchedule(Schedule schedule);

    /**
     * 根据课程ID删除排课记录
     */
    void deleteByCourseId(Integer courseId);
}
