package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.VisitLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface VisitLogMapper {

    /** 插入访问记录 */
    void insertVisitLog(VisitLog visitLog);

    /** 按业务编号和角色查询访问日志 */
    List<VisitLog> findByUserIdAndRole(@Param("userId") String userId, @Param("role") String role);

    /** 总访问量 */
    int getTotalVisits();

    /** 今日访问量 */
    int getTodayVisits();

    /** 本周访问量 */
    int getWeekVisits();

    /** 本月访问量 */
    int getMonthVisits();

    /** 本年访问量 */
    int getYearVisits();

    /** 按日统计：从startDate到endDate每天的访问量 */
    List<Map<String, Object>> getDailyStats(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 今日按小时统计访问量（0-23点） */
    List<Map<String, Object>> getTodayHourlyStats();

    /** 按月统计：从startMonth到endMonth每月的访问量 */
    List<Map<String, Object>> getMonthlyStats(@Param("startMonth") String startMonth, @Param("endMonth") String endMonth);

    /** 按年统计所有年份的访问量 */
    List<Map<String, Object>> getYearlyStats();
}
