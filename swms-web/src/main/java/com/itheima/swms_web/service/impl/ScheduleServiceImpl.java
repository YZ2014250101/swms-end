package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.mapper.ScheduleMapper;
import com.itheima.swms_web.service.ScheduleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Resource
    private ScheduleMapper scheduleMapper;

    @Override
    public List<Schedule> getStudentSchedule(Integer studentId) {
        return scheduleMapper.selectStudentSchedule(studentId);
    }

    @Override
    public List<Schedule> getScheduleByCourseId(Integer courseId) {
        return scheduleMapper.selectByCourseId(courseId);
    }
}