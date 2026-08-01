package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Schedule;
import com.itheima.swms_web.mapper.ScheduleMapper;
import com.itheima.swms_web.service.ScheduleService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Resource
    private ScheduleMapper scheduleMapper;

    @Override
    public List<Schedule> getStudentSchedule(Integer studentId) {
        return scheduleMapper.selectStudentSchedule(studentId);
    }

    @Override
    public Map<String, Object> getStudentScheduleGrid(Integer studentId, Integer week) {
        List<Schedule> allSchedules = scheduleMapper.selectStudentSchedule(studentId);

        // 解析所有排课的有效周次
        Set<Integer> validWeeks = new TreeSet<>();
        for (Schedule s : allSchedules) {
            validWeeks.addAll(parseWeekRange(s.getWeekRange()));
        }

        // 确定目标周次：未指定或指定周无课时，自动跳到第一个有课的周
        int targetWeek = week != null ? week : 1;
        boolean autoSwitched = false;
        if (!allSchedules.isEmpty() && !validWeeks.contains(targetWeek)) {
            targetWeek = validWeeks.isEmpty() ? 1 : validWeeks.iterator().next();
            autoSwitched = true;
        }

        // 过滤当前周次的排课
        final int finalWeek = targetWeek;
        List<Schedule> weekSchedules = allSchedules.stream()
                .filter(s -> isWeekInRange(s.getWeekRange(), finalWeek))
                .collect(Collectors.toList());

        // 构建课表网格: Map<星期几, Map<起始节次, Schedule>>
        Map<Integer, Map<Integer, Schedule>> scheduleMap = new HashMap<>();
        for (Schedule s : weekSchedules) {
            scheduleMap.computeIfAbsent(s.getWeekDay(), k -> new HashMap<>())
                    .put(s.getStartSection(), s);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("scheduleMap", scheduleMap);
        result.put("validWeeks", validWeeks);
        result.put("currentWeek", finalWeek);
        result.put("autoSwitched", autoSwitched);
        result.put("hasSchedules", !allSchedules.isEmpty());
        result.put("weekScheduleCount", weekSchedules.size());
        return result;
    }

    @Override
    public List<Schedule> getScheduleByCourseId(Integer courseId) {
        return scheduleMapper.selectByCourseId(courseId);
    }

    @Override
    public Set<Integer> parseWeekRange(String weekRange) {
        Set<Integer> weeks = new TreeSet<>();
        if (weekRange == null || weekRange.trim().isEmpty()) {
            return weeks;
        }
        String[] parts = weekRange.split(",");
        for (String part : parts) {
            part = part.trim().replace("周", "").replace(" ", "");
            try {
                if (part.contains("-")) {
                    String[] range = part.split("-");
                    int start = Integer.parseInt(range[0].trim());
                    int end = Integer.parseInt(range[1].trim());
                    for (int i = start; i <= end; i++) {
                        weeks.add(i);
                    }
                } else if (!part.isEmpty()) {
                    weeks.add(Integer.parseInt(part));
                }
            } catch (NumberFormatException e) {
                // 跳过格式无效的片段
            }
        }
        return weeks;
    }

    private boolean isWeekInRange(String weekRange, int week) {
        if (weekRange == null || weekRange.trim().isEmpty()) {
            return true;
        }
        return parseWeekRange(weekRange).contains(week);
    }
}
