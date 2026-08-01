package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Schedule;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ScheduleService {

    /**
     * 获取学生所有排课记录（不过滤周次）
     */
    List<Schedule> getStudentSchedule(Integer studentId);

    /**
     * 获取学生某一周的课表网格数据
     * @param studentId 学生ID
     * @param week 周次（如果为null则自动选择第一个有课的周）
     * @return Map包含: scheduleMap(星期->节次->Schedule), validWeeks, currentWeek, autoSwitched
     */
    Map<String, Object> getStudentScheduleGrid(Integer studentId, Integer week);

    /**
     * 根据课程ID查询排课信息
     */
    List<Schedule> getScheduleByCourseId(Integer courseId);

    /**
     * 解析周次范围字符串为Set
     * @param weekRange 如 "1-16周" 或 "1-8,10-16"
     * @return 周次集合
     */
    Set<Integer> parseWeekRange(String weekRange);
}
