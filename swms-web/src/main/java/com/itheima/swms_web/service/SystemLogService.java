package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.SystemLog;
import java.util.List;

public interface SystemLogService {
    List<SystemLog> findAll();
    List<SystemLog> findByType(String type);
    List<SystemLog> findByDateRange(String startDate, String endDate);
    void add(SystemLog log);
    void cleanAll();
}
