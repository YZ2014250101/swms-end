package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Homework;
import com.itheima.swms_web.entity.HomeworkSubmission;
import java.util.List;
import java.util.Map;

public interface HomeworkService {
    // 作业管理
    List<Homework> findByCourseId(Integer courseId);
    Homework findById(Integer id);
    void add(Homework homework);
    void update(Homework homework);
    void delete(Integer id);

    // 提交管理
    List<HomeworkSubmission> findSubmissionsByHomeworkId(Integer homeworkId);
    HomeworkSubmission findSubmissionById(Integer id);
    HomeworkSubmission findSubmission(Integer homeworkId, Integer studentId);
    void submit(HomeworkSubmission submission);
    void resubmit(HomeworkSubmission submission);
    void grade(Integer submissionId, Integer score, String comment);
    void deleteSubmission(Integer id);

    // 统计
    List<Map<String, Object>> findUnsubmittedStudents(Integer homeworkId);
}
