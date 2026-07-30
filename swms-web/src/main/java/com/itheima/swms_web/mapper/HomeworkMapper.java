package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Homework;
import com.itheima.swms_web.entity.HomeworkSubmission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface HomeworkMapper {

    // ===== 作业相关 =====
    List<Homework> findByCourseId(Integer courseId);
    Homework findById(Integer id);
    int insert(Homework homework);
    int update(Homework homework);
    int deleteById(Integer id);

    // ===== 提交相关 =====
    List<HomeworkSubmission> findSubmissionsByHomeworkId(Integer homeworkId);
    HomeworkSubmission findSubmissionById(Integer id);
    HomeworkSubmission findSubmission(@Param("homeworkId") Integer homeworkId, @Param("studentId") Integer studentId);
    int insertSubmission(HomeworkSubmission submission);
    int updateSubmission(HomeworkSubmission submission);
    int deleteSubmission(Integer id);

    // 统计未提交学生
    List<Map<String, Object>> findUnsubmittedStudents(Integer homeworkId);
}
