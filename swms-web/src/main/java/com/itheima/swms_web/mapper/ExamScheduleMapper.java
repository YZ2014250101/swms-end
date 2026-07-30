package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.ExamSchedule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 考试安排数据访问接口
 */
@Mapper
public interface ExamScheduleMapper {
    
    /**
     * 查询所有考试安排（关联课程和监考教师信息）
     */
    List<ExamSchedule> selectAll();
    
    /**
     * 根据ID查询考试安排
     */
    ExamSchedule selectById(Integer id);
    
    /**
     * 根据课程ID查询考试安排
     */
    List<ExamSchedule> selectByCourseId(Integer courseId);
    
    /**
     * 根据监考教师ID查询考试安排
     */
    List<ExamSchedule> selectByInvigilatorId(Integer invigilatorId);
    
    /**
     * 根据考试日期查询考试安排
     */
    List<ExamSchedule> selectByExamDate(String examDate);
    
    /**
     * 新增考试安排
     */
    int insert(ExamSchedule examSchedule);
    
    /**
     * 修改考试安排
     */
    int update(ExamSchedule examSchedule);
    
    /**
     * 删除考试安排
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除考试安排
     */
    int deleteByIds(List<Integer> ids);

    /**
     * 根据学生ID查询考试安排（学生端查看自己的考试安排）
     */
    List<ExamSchedule> selectByStudentId(Integer studentId);
}
