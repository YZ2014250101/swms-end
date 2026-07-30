package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Attendance;
import com.itheima.swms_web.mapper.AttendanceMapper;
import com.itheima.swms_web.service.AttendanceService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/**
 * 考勤服务实现类
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    @Resource
    private AttendanceMapper attendanceMapper;

    @Override
    public List<Attendance> findByCourseId(Integer courseId) {
        return attendanceMapper.selectByCourseId(courseId);
    }

    @Override
    public List<Attendance> findByCourseAndDate(Integer courseId, String attendanceDate) {
        return attendanceMapper.selectByCourseAndDate(courseId, attendanceDate);
    }

    @Override
    public List<Attendance> findByStudentId(Integer studentId) {
        return attendanceMapper.selectByStudentId(studentId);
    }

    @Override
    public List<Attendance> findByStudentAndCourse(Integer studentId, Integer courseId) {
        return attendanceMapper.selectByStudentAndCourse(studentId, courseId);
    }

    @Override
    public Attendance findById(Integer id) {
        return attendanceMapper.selectById(id);
    }

    @Override
    @Transactional
    public void add(Attendance attendance) {
        attendanceMapper.insert(attendance);
    }

    @Override
    @Transactional
    public void update(Attendance attendance) {
        attendanceMapper.update(attendance);
    }

    @Override
    @Transactional
    public void batchAdd(List<Attendance> attendanceList) {
        if (attendanceList != null && !attendanceList.isEmpty()) {
            attendanceMapper.batchInsert(attendanceList);
        }
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        attendanceMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getCourseStats(Integer courseId) {
        Map<String, Object> raw = attendanceMapper.selectCourseStats(courseId);
        return normalizeStats(raw);
    }

    @Override
    public Map<String, Object> getStudentStats(Integer studentId) {
        Map<String, Object> raw = attendanceMapper.selectStudentStats(studentId);
        return normalizeStats(raw);
    }

    private Map<String, Object> normalizeStats(Map<String, Object> raw) {
        Map<String, Object> result = new HashMap<>();
        int total = toInt(raw.get("total_count"));
        int normal = toInt(raw.get("normal_count"));
        int late = toInt(raw.get("late_count"));
        int early = toInt(raw.get("early_count"));
        int absent = toInt(raw.get("absent_count"));
        int leave = toInt(raw.get("leave_count"));

        result.put("totalCount", total);
        result.put("normalCount", normal);
        result.put("lateCount", late);
        result.put("earlyCount", early);
        result.put("absentCount", absent);
        result.put("leaveCount", leave);
        // 出勤率 = (出勤+迟到+早退+请假) / 总数
        double attendanceRate = total > 0 
            ? Math.round((normal + late + early + leave) * 100.0 / total * 100.0) / 100.0 
            : 0;
        result.put("attendanceRate", attendanceRate);
        // 缺勤率
        double absentRate = total > 0 
            ? Math.round(absent * 100.0 / total * 100.0) / 100.0 
            : 0;
        result.put("absentRate", absentRate);
        return result;
    }

    private int toInt(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).intValue();
        try {
            return Integer.parseInt(obj.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 1: return "出勤";
            case 2: return "迟到";
            case 3: return "早退";
            case 4: return "缺勤";
            case 5: return "请假";
            default: return "未知";
        }
    }

    @Override
    public String getStatusColor(Integer status) {
        if (status == null) return "#999";
        switch (status) {
            case 1: return "#27ae60";  // 绿色
            case 2: return "#f39c12";  // 橙色
            case 3: return "#e67e22";  // 深橙色
            case 4: return "#e74c3c";  // 红色
            case 5: return "#3498db";  // 蓝色
            default: return "#999";
        }
    }
}
