package com.itheima.swms_web.service;
import java.util.List;
import com.itheima.swms_web.entity.Schedule;
public interface ScheduleService {
    List<Schedule> getStudentSchedule(Integer studentId);
    List<Schedule> getScheduleByCourseId(Integer courseId);
}