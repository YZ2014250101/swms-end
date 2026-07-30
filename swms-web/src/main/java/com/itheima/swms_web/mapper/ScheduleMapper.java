package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 排课数据访问接口
 * 提供排课记录的增删改查操作
 */
@Mapper
public interface ScheduleMapper {
    /**
     * 根据学生id查询所有已选课程的排课信息（用于个人课表展示）
     * @param studentId 学生ID
     * @return 排课信息列表
     */
    List<Schedule> selectStudentSchedule(Integer studentId);
    
    /**
     * 根据课程id查询排课时间地点（用于课程详情页展示）
     * @param courseId 课程ID
     * @return 排课信息列表
     */
    List<Schedule> selectByCourseId(Integer courseId);
    
    /**
     * 新增排课记录
     * @param schedule 排课对象
     */
    void insertSchedule(Schedule schedule);
}