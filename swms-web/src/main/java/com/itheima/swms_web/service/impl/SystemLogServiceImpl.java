package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.SystemLog;
import com.itheima.swms_web.mapper.SystemLogMapper;
import com.itheima.swms_web.service.SystemLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SystemLogServiceImpl implements SystemLogService {
    @Resource
    private SystemLogMapper systemLogMapper;

    @Override
    public List<SystemLog> findAll() { return systemLogMapper.selectAll(); }
    @Override
    public List<SystemLog> findByType(String type) { return systemLogMapper.selectByType(type); }
    @Override
    public List<SystemLog> findByDateRange(String startDate, String endDate) { return systemLogMapper.selectByDateRange(startDate, endDate); }
    @Override
    @Transactional
    public void add(SystemLog log) { systemLogMapper.insert(log); }
    @Override
    @Transactional
    public void cleanAll() { systemLogMapper.deleteAll(); }
}
