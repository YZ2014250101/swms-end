package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 成绩数据访问接口
 */
@Mapper
public interface GradeMapper {
    
    /**
     * 查询所有成绩（关联学生、课程、教师信息）
     */
    List<Grade> selectAll();
    
    /**
     * 根据ID查询成绩
     */
    Grade selectById(Integer id);
    
    /**
     * 根据学生ID查询成绩
     */
    List<Grade> selectByStudentId(Integer studentId);
    
    /**
     * 根据课程ID查询成绩
     */
    List<Grade> selectByCourseId(Integer courseId);
    
    /**
     * 根据课程ID和教师ID查询成绩
     */
    List<Grade> selectByCourseAndTeacher(@Param("courseId") Integer courseId, 
                                         @Param("teacherId") Integer teacherId);
    
    /**
     * 根据学生ID和课程ID查询成绩
     */
    Grade selectByStudentAndCourse(@Param("studentId") Integer studentId, 
                                   @Param("courseId") Integer courseId);
    
    /**
     * 根据教师ID查询该教师所有课程的成绩
     */
    List<Grade> selectByTeacherId(Integer teacherId);
    
    /**
     * 根据状态查询成绩
     */
    List<Grade> selectByStatus(Integer status);
    
    /**
     * 查询申诉中的成绩
     */
    List<Grade> selectAppealPending();
    
    /**
     * 新增成绩
     */
    int insert(Grade grade);
    
    /**
     * 修改成绩
     */
    int update(Grade grade);
    
    /**
     * 删除成绩
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除成绩
     */
    int deleteByIds(List<Integer> ids);
    
    /**
     * 更新成绩状态
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status, 
                     @Param("rejectReason") String rejectReason);
    
    /**
     * 更新申诉状态
     */
    int updateAppealStatus(@Param("id") Integer id, @Param("appealStatus") Integer appealStatus,
                           @Param("appealReply") String appealReply);
    
    /**
     * 批量新增成绩
     */
    int batchInsert(List<Grade> grades);
    
    /**
     * 根据课程ID查询成绩统计（用于统计分析）
     */
    List<Grade> selectByCourseIdForStats(Integer courseId);
    
    /**
     * 学生提交申诉
     */
    int submitAppeal(@Param("id") Integer id, @Param("appealReason") String appealReason);
}
