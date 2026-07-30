package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Homework;
import com.itheima.swms_web.entity.HomeworkSubmission;
import com.itheima.swms_web.mapper.HomeworkMapper;
import com.itheima.swms_web.service.HomeworkService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class HomeworkServiceImpl implements HomeworkService {

    @Resource
    private HomeworkMapper homeworkMapper;

    @Override
    public List<Homework> findByCourseId(Integer courseId) {
        return homeworkMapper.findByCourseId(courseId);
    }

    @Override
    public Homework findById(Integer id) {
        return homeworkMapper.findById(id);
    }

    @Override
    @Transactional
    public void add(Homework homework) {
        homeworkMapper.insert(homework);
    }

    @Override
    @Transactional
    public void update(Homework homework) {
        homeworkMapper.update(homework);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        homeworkMapper.deleteById(id);
    }

    @Override
    public List<HomeworkSubmission> findSubmissionsByHomeworkId(Integer homeworkId) {
        return homeworkMapper.findSubmissionsByHomeworkId(homeworkId);
    }

    @Override
    public HomeworkSubmission findSubmissionById(Integer id) {
        return homeworkMapper.findSubmissionById(id);
    }

    @Override
    public HomeworkSubmission findSubmission(Integer homeworkId, Integer studentId) {
        return homeworkMapper.findSubmission(homeworkId, studentId);
    }

    @Override
    @Transactional
    public void submit(HomeworkSubmission submission) {
        homeworkMapper.insertSubmission(submission);
    }

    @Override
    @Transactional
    public void resubmit(HomeworkSubmission submission) {
        submission.setSubmitTime(LocalDateTime.now());
        homeworkMapper.updateSubmission(submission);
    }

    @Override
    @Transactional
    public void grade(Integer submissionId, Integer score, String comment) {
        HomeworkSubmission s = new HomeworkSubmission();
        s.setId(submissionId);
        s.setScore(score);
        s.setComment(comment);
        homeworkMapper.updateSubmission(s);
    }

    @Override
    @Transactional
    public void deleteSubmission(Integer id) {
        homeworkMapper.deleteSubmission(id);
    }

    @Override
    public List<Map<String, Object>> findUnsubmittedStudents(Integer homeworkId) {
        return homeworkMapper.findUnsubmittedStudents(homeworkId);
    }
}
