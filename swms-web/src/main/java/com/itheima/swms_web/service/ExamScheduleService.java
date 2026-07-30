package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.ExamSchedule;
import java.util.List;

/**
 * 考试安排服务接口
 */
public interface ExamScheduleService {
    
    /**
     * 查询所有考试安排
     */
    List<ExamSchedule> findAll();
    
    /**
     * 根据ID查询考试安排
     */
    ExamSchedule findById(Integer id);
    
    /**
     * 根据课程ID查询考试安排
     */
    List<ExamSchedule> findByCourseId(Integer courseId);
    
    /**
     * 根据监考教师ID查询考试安排
     */
    List<ExamSchedule> findByInvigilatorId(Integer invigilatorId);
    
    /**
     * 根据考试日期查询考试安排
     */
    List<ExamSchedule> findByExamDate(String examDate);
    
    /**
     * 新增考试安排
     */
    void add(ExamSchedule examSchedule);
    
    /**
     * 修改考试安排
     */
    void update(ExamSchedule examSchedule);
    
    /**
     * 删除考试安排
     */
    void delete(Integer id);
    
    /**
     * 批量删除考试安排
     */
    void deleteBatch(List<Integer> ids);
    
    /**
     * 批量新增考试安排
     */
    void addBatch(List<ExamSchedule> examSchedules);

    /**
     * 根据学生ID查询考试安排（学生端查看）
     */
    List<ExamSchedule> findByStudentId(Integer studentId);
}
