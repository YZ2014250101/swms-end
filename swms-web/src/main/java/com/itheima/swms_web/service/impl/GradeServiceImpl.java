package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Grade;

import com.itheima.swms_web.mapper.CourseMapper;
import com.itheima.swms_web.mapper.GradeMapper;
import com.itheima.swms_web.service.GradeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/**
 * 成绩服务实现类
 */
@Service
public class GradeServiceImpl implements GradeService {
    
    @Resource
    private GradeMapper gradeMapper;
    
    @Resource
    private CourseMapper courseMapper;
    
    @Override
    public List<Grade> findAll() {
        return gradeMapper.selectAll();
    }
    
    @Override
    public Grade findById(Integer id) {
        return gradeMapper.selectById(id);
    }
    
    @Override
    public List<Grade> findByStudentId(Integer studentId) {
        return gradeMapper.selectByStudentId(studentId);
    }
    
    @Override
    public List<Grade> findByCourseId(Integer courseId) {
        return gradeMapper.selectByCourseId(courseId);
    }
    
    @Override
    public List<Grade> findByCourseAndTeacher(Integer courseId, Integer teacherId) {
        return gradeMapper.selectByCourseAndTeacher(courseId, teacherId);
    }
    
    @Override
    public Grade findByStudentAndCourse(Integer studentId, Integer courseId) {
        return gradeMapper.selectByStudentAndCourse(studentId, courseId);
    }
    
    @Override
    public List<Grade> findByTeacherId(Integer teacherId) {
        return gradeMapper.selectByTeacherId(teacherId);
    }
    
    @Override
    public List<Grade> findByStatus(Integer status) {
        return gradeMapper.selectByStatus(status);
    }
    
    @Override
    public List<Grade> findAppealPending() {
        return gradeMapper.selectAppealPending();
    }
    
    /**
     * 自动核算综合成绩
     * 公式：平时成绩 * 30% + 期末成绩 * 70%
     */
    @Override
    public Double calculateTotalScore(Double dailyScore, Double finalScore) {
        if (dailyScore != null && finalScore != null) {
            // 保留两位小数
            double total = dailyScore * 0.3 + finalScore * 0.7;
            return Math.round(total * 100.0) / 100.0;
        }
        return null;
    }
    
    @Override
    @Transactional
    public void add(Grade grade) {
        // 自动计算综合成绩
        grade.setTotalScore(calculateTotalScore(grade.getDailyScore(), grade.getFinalScore()));
        // 设置默认状态为待审核
        if (grade.getStatus() == null) {
            grade.setStatus(0);
        }
        if (grade.getAppealStatus() == null) {
            grade.setAppealStatus(0);
        }
        gradeMapper.insert(grade);
    }
    
    @Override
    @Transactional
    public void update(Grade grade) {
        // 自动计算综合成绩
        grade.setTotalScore(calculateTotalScore(grade.getDailyScore(), grade.getFinalScore()));
        gradeMapper.update(grade);
    }
    
    @Override
    @Transactional
    public void delete(Integer id) {
        gradeMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void deleteBatch(List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            gradeMapper.deleteByIds(ids);
        }
    }
    
    @Override
    @Transactional
    public void publish(Integer id) {
        // 发布成绩，状态变为已发布
        gradeMapper.updateStatus(id, 1, null);
    }
    
    @Override
    @Transactional
    public void reject(Integer id, String rejectReason) {
        // 驳回成绩
        gradeMapper.updateStatus(id, 2, rejectReason);
    }
    
    @Override
    @Transactional
    public void publishBatch(List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            for (Integer id : ids) {
                gradeMapper.updateStatus(id, 1, null);
            }
        }
    }
    
    @Override
    @Transactional
    public void handleAppeal(Integer id, Integer appealStatus, String appealReply) {
        if (appealStatus == null) {
            return;
        }
        gradeMapper.updateAppealStatus(id, appealStatus, appealReply);
        // 如果申诉通过，将状态重置为待审核
        if (Integer.valueOf(2).equals(appealStatus)) {
            gradeMapper.updateStatus(id, 0, null);
        }
    }
    
    @Override
    @Transactional
    public void batchImport(List<Grade> grades) {
        if (grades != null && !grades.isEmpty()) {
            for (Grade grade : grades) {
                // 自动计算每条成绩的综合成绩
                grade.setTotalScore(calculateTotalScore(grade.getDailyScore(), grade.getFinalScore()));
                if (grade.getStatus() == null) {
                    grade.setStatus(0);
                }
                if (grade.getAppealStatus() == null) {
                    grade.setAppealStatus(0);
                }
                // 检查是否已存在，存在则更新，不存在则新增
                Grade existing = gradeMapper.selectByStudentAndCourse(grade.getStudentId(), grade.getCourseId());
                if (existing != null) {
                    grade.setId(existing.getId());
                    gradeMapper.update(grade);
                } else {
                    gradeMapper.insert(grade);
                }
            }
        }
    }
    
    @Override
    public List<Grade> findByCourseIdForStats(Integer courseId) {
        return gradeMapper.selectByCourseIdForStats(courseId);
    }
    
    /**
     * 计算课程成绩统计信息
     * 返回：总人数、最高分、最低分、平均分、各分数段人数分布
     */
    @Override
    public Map<String, Object> getCourseStats(Integer courseId) {
        List<Grade> grades = findByCourseIdForStats(courseId);
        Map<String, Object> stats = new HashMap<>();
        
        if (grades.isEmpty()) {
            stats.put("totalCount", 0);
            stats.put("maxScore", 0);
            stats.put("minScore", 0);
            stats.put("avgScore", 0);
            stats.put("scoreDistribution", new HashMap<>());
            return stats;
        }
        
        int totalCount = grades.size();
        double maxScore = Double.MIN_VALUE;
        double minScore = Double.MAX_VALUE;
        double sumScore = 0;
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("优秀(90-100)", 0);
        distribution.put("良好(80-89)", 0);
        distribution.put("中等(70-79)", 0);
        distribution.put("及格(60-69)", 0);
        distribution.put("不及格(<60)", 0);
        
        for (Grade g : grades) {
            double score = g.getTotalScore() != null ? g.getTotalScore() : 0;
            if (score > maxScore) maxScore = score;
            if (score < minScore) minScore = score;
            sumScore += score;
            
            // 分数段分布
            if (score >= 90) {
                distribution.put("优秀(90-100)", distribution.get("优秀(90-100)") + 1);
            } else if (score >= 80) {
                distribution.put("良好(80-89)", distribution.get("良好(80-89)") + 1);
            } else if (score >= 70) {
                distribution.put("中等(70-79)", distribution.get("中等(70-79)") + 1);
            } else if (score >= 60) {
                distribution.put("及格(60-69)", distribution.get("及格(60-69)") + 1);
            } else {
                distribution.put("不及格(<60)", distribution.get("不及格(<60)") + 1);
            }
        }
        
        stats.put("totalCount", totalCount);
        stats.put("maxScore", Math.round(maxScore * 100.0) / 100.0);
        stats.put("minScore", Math.round(minScore * 100.0) / 100.0);
        stats.put("avgScore", Math.round(sumScore / totalCount * 100.0) / 100.0);
        stats.put("scoreDistribution", distribution);
        
        return stats;
    }
    
    /**
     * 计算学生GPA
     * 绩点计算：
     * 90-100: 4.0
     * 85-89: 3.7
     * 82-84: 3.3
     * 78-81: 3.0
     * 75-77: 2.7
     * 72-74: 2.3
     * 68-71: 2.0
     * 64-67: 1.5
     * 60-63: 1.0
     * <60: 0
     */
    @Override
    public Map<String, Object> calculateGPA(Integer studentId) {
        List<Grade> grades = gradeMapper.selectByStudentId(studentId);
        Map<String, Object> result = new HashMap<>();
        
        double totalCredit = 0;       // 总学分
        double earnedCredit = 0;      // 已修学分
        double totalPoint = 0;        // 总绩点（学分*绩点）
        int courseCount = 0;          // 课程数
        int passCount = 0;            // 通过课程数
        
        for (Grade g : grades) {
            // 只统计已发布的成绩
            if (g.getStatus() == null || g.getStatus() != 1) continue;
            // 跳过没有成绩的记录
            if (g.getTotalScore() == null) continue;
            
            Course course = courseMapper.selectCourseById(g.getCourseId());
            if (course == null || course.getCredit() == null) continue;
            
            double credit = course.getCredit();
            double score = g.getTotalScore();
            double point = calcPoint(score);
            
            totalCredit += credit;
            courseCount++;
            
            if (score >= 60) {
                earnedCredit += credit;
                totalPoint += credit * point;
                passCount++;
            }
        }
        
        double gpa = totalCredit > 0 ? Math.round(totalPoint / totalCredit * 100.0) / 100.0 : 0;
        
        result.put("totalCredit", Math.round(totalCredit * 100.0) / 100.0);
        result.put("earnedCredit", Math.round(earnedCredit * 100.0) / 100.0);
        result.put("totalPoint", Math.round(totalPoint * 100.0) / 100.0);
        result.put("gpa", gpa);
        result.put("courseCount", courseCount);
        result.put("passCount", passCount);
        result.put("failCount", courseCount - passCount);
        
        return result;
    }
    
    /**
     * 根据百分制分数计算绩点
     */
    private double calcPoint(double score) {
        if (score >= 90) return 4.0;
        if (score >= 85) return 3.7;
        if (score >= 82) return 3.3;
        if (score >= 78) return 3.0;
        if (score >= 75) return 2.7;
        if (score >= 72) return 2.3;
        if (score >= 68) return 2.0;
        if (score >= 64) return 1.5;
        if (score >= 60) return 1.0;
        return 0;
    }
    
    /**
     * 提交成绩申诉
     */
    @Override
    @Transactional
    public void submitAppeal(Integer gradeId, String appealReason) {
        gradeMapper.submitAppeal(gradeId, appealReason);
    }
}
