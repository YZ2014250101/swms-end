package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Grade;
import java.util.List;
import java.util.Map;

/**
 * 成绩服务接口
 */
public interface GradeService {
    
    /**
     * 查询所有成绩
     */
    List<Grade> findAll();
    
    /**
     * 根据ID查询成绩
     */
    Grade findById(Integer id);
    
    /**
     * 根据学生ID查询成绩
     */
    List<Grade> findByStudentId(Integer studentId);
    
    /**
     * 根据课程ID查询成绩
     */
    List<Grade> findByCourseId(Integer courseId);
    
    /**
     * 根据课程ID和教师ID查询成绩
     */
    List<Grade> findByCourseAndTeacher(Integer courseId, Integer teacherId);
    
    /**
     * 根据学生ID和课程ID查询成绩
     */
    Grade findByStudentAndCourse(Integer studentId, Integer courseId);
    
    /**
     * 根据教师ID查询该教师所有课程的成绩
     */
    List<Grade> findByTeacherId(Integer teacherId);
    
    /**
     * 根据状态查询成绩
     */
    List<Grade> findByStatus(Integer status);
    
    /**
     * 查询申诉中的成绩
     */
    List<Grade> findAppealPending();
    
    /**
     * 新增成绩（自动计算综合成绩）
     */
    void add(Grade grade);
    
    /**
     * 修改成绩（自动计算综合成绩）
     */
    void update(Grade grade);
    
    /**
     * 删除成绩
     */
    void delete(Integer id);
    
    /**
     * 批量删除成绩
     */
    void deleteBatch(List<Integer> ids);
    
    /**
     * 发布成绩（审核通过）
     */
    void publish(Integer id);
    
    /**
     * 驳回成绩
     */
    void reject(Integer id, String rejectReason);
    
    /**
     * 批量发布成绩
     */
    void publishBatch(List<Integer> ids);
    
    /**
     * 处理申诉
     */
    void handleAppeal(Integer id, Integer appealStatus, String appealReply);
    
    /**
     * 批量导入成绩
     */
    void batchImport(List<Grade> grades);
    
    /**
     * 根据课程ID查询成绩统计
     */
    List<Grade> findByCourseIdForStats(Integer courseId);
    
    /**
     * 计算课程成绩统计信息
     * 返回：总人数、最高分、最低分、平均分、各分数段人数分布
     */
    Map<String, Object> getCourseStats(Integer courseId);
    
    /**
     * 自动核算综合成绩
     * 公式：平时成绩 * 30% + 期末成绩 * 70%
     */
    Double calculateTotalScore(Double dailyScore, Double finalScore);
    
    /**
     * 计算学生GPA
     * 返回：总学分、已修学分、总绩点、GPA
     */
    Map<String, Object> calculateGPA(Integer studentId);
    
    /**
     * 提交成绩申诉
     */
    void submitAppeal(Integer gradeId, String appealReason);
}
