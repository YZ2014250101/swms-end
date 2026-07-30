package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.ExamSchedule;
import com.itheima.swms_web.mapper.ExamScheduleMapper;
import com.itheima.swms_web.service.ExamScheduleService;
import com.itheima.swms_web.service.CourseService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 考试安排服务实现类
 * 在新增/更新考试安排时同步更新课程表的考试时间
 */
@Service
public class ExamScheduleServiceImpl implements ExamScheduleService {
    
    @Resource
    private ExamScheduleMapper examScheduleMapper;
    
    @Resource
    private CourseService courseService;
    
    @Override
    public List<ExamSchedule> findAll() {
        return examScheduleMapper.selectAll();
    }
    
    @Override
    public ExamSchedule findById(Integer id) {
        return examScheduleMapper.selectById(id);
    }
    
    @Override
    public List<ExamSchedule> findByCourseId(Integer courseId) {
        return examScheduleMapper.selectByCourseId(courseId);
    }
    
    @Override
    public List<ExamSchedule> findByInvigilatorId(Integer invigilatorId) {
        return examScheduleMapper.selectByInvigilatorId(invigilatorId);
    }
    
    @Override
    public List<ExamSchedule> findByExamDate(String examDate) {
        return examScheduleMapper.selectByExamDate(examDate);
    }
    
    /**
     * 解析考试时间并同步更新课程表的考试时间字段
     * 考试安排中的格式：examDate(yyyy-MM-dd) + examTime(HH:mm-HH:mm)
     * 转换为课程表格式：examStartTime(yyyy-MM-dd HH:mm:00) + examEndTime(yyyy-MM-dd HH:mm:00)
     */
    private void syncExamTimeToCourse(ExamSchedule examSchedule) {
        if (examSchedule.getCourseId() != null && examSchedule.getExamDate() != null && examSchedule.getExamTime() != null) {
            // 解析考试时间段（格式：HH:mm-HH:mm）
            String[] timeParts = examSchedule.getExamTime().split("-");
            if (timeParts.length == 2) {
                // 构建完整的考试开始时间：日期 + 空格 + 开始时间 + :00
                String examStartTime = examSchedule.getExamDate() + " " + timeParts[0] + ":00";
                // 构建完整的考试结束时间：日期 + 空格 + 结束时间 + :00
                String examEndTime = examSchedule.getExamDate() + " " + timeParts[1] + ":00";
                // 调用课程服务更新课程的考试时间
                courseService.updateExamTime(examSchedule.getCourseId(), examStartTime, examEndTime);
            }
        }
    }
    
    @Override
    @Transactional
    public void add(ExamSchedule examSchedule) {
        // 新增考试安排
        examScheduleMapper.insert(examSchedule);
        // 同步更新课程表的考试时间
        syncExamTimeToCourse(examSchedule);
    }
    
    @Override
    @Transactional
    public void update(ExamSchedule examSchedule) {
        // 更新考试安排
        examScheduleMapper.update(examSchedule);
        // 同步更新课程表的考试时间
        syncExamTimeToCourse(examSchedule);
    }
    
    @Override
    public void delete(Integer id) {
        examScheduleMapper.deleteById(id);
    }
    
    @Override
    public void deleteBatch(List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            examScheduleMapper.deleteByIds(ids);
        }
    }
    
    @Override
    @Transactional
    public void addBatch(List<ExamSchedule> examSchedules) {
        if (examSchedules != null && !examSchedules.isEmpty()) {
            for (ExamSchedule schedule : examSchedules) {
                examScheduleMapper.insert(schedule);
                syncExamTimeToCourse(schedule);
            }
        }
    }

    @Override
    public List<ExamSchedule> findByStudentId(Integer studentId) {
        return examScheduleMapper.selectByStudentId(studentId);
    }
}
