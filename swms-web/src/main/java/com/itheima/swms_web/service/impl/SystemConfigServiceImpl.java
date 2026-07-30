package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.SystemConfig;
import com.itheima.swms_web.mapper.SystemConfigMapper;
import com.itheima.swms_web.service.SystemConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 系统配置服务实现类
 * 实现系统级别的配置管理，如选课总开关、选课时间段等
 */
@Service
public class SystemConfigServiceImpl implements SystemConfigService {
    
    // 系统配置数据访问对象
    @Resource
    private SystemConfigMapper systemConfigMapper;

    // 选课总开关配置键
    private static final String GLOBAL_SELECTABLE_KEY = "global_selectable";
    // 选课开始时间配置键
    private static final String SELECT_START_TIME_KEY = "select_start_time";
    // 选课结束时间配置键
    private static final String SELECT_END_TIME_KEY = "select_end_time";
    
    // 时间格式化器
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 获取选课总开关状态
     * @return true开启 false关闭
     */
    @Override
    public boolean getGlobalSelectable() {
        SystemConfig config = systemConfigMapper.selectByConfigKey(GLOBAL_SELECTABLE_KEY);
        if (config == null) {
            return false;
        }
        return "1".equals(config.getConfigValue());
    }

    /**
     * 设置选课总开关状态
     * @param enabled true开启 false关闭
     */
    @Override
    public void setGlobalSelectable(boolean enabled) {
        SystemConfig config = systemConfigMapper.selectByConfigKey(GLOBAL_SELECTABLE_KEY);
        if (config == null) {
            config = new SystemConfig();
            config.setConfigKey(GLOBAL_SELECTABLE_KEY);
            config.setConfigValue(enabled ? "1" : "0");
            config.setConfigDesc("选课总开关");
            systemConfigMapper.insertConfig(config);
        } else {
            systemConfigMapper.updateConfigValue(GLOBAL_SELECTABLE_KEY, enabled ? "1" : "0");
        }
    }

    /**
     * 获取选课开始时间
     * @return 开始时间字符串，格式：yyyy-MM-dd HH:mm:ss，如果未设置返回空字符串
     */
    @Override
    public String getSelectStartTime() {
        SystemConfig config = systemConfigMapper.selectByConfigKey(SELECT_START_TIME_KEY);
        if (config == null) {
            return "";
        }
        return config.getConfigValue();
    }

    /**
     * 获取选课结束时间
     * @return 结束时间字符串，格式：yyyy-MM-dd HH:mm:ss，如果未设置返回空字符串
     */
    @Override
    public String getSelectEndTime() {
        SystemConfig config = systemConfigMapper.selectByConfigKey(SELECT_END_TIME_KEY);
        if (config == null) {
            return "";
        }
        return config.getConfigValue();
    }

    /**
     * 设置选课时间段
     * 如果配置不存在则新增，存在则更新
     * @param startTime 开始时间，格式：yyyy-MM-dd HH:mm:ss
     * @param endTime 结束时间，格式：yyyy-MM-dd HH:mm:ss
     */
    @Override
    public void setSelectTimeRange(String startTime, String endTime) {
        // 设置开始时间
        SystemConfig startConfig = systemConfigMapper.selectByConfigKey(SELECT_START_TIME_KEY);
        if (startConfig == null) {
            startConfig = new SystemConfig();
            startConfig.setConfigKey(SELECT_START_TIME_KEY);
            startConfig.setConfigValue(startTime);
            startConfig.setConfigDesc("选课开始时间");
            systemConfigMapper.insertConfig(startConfig);
        } else {
            systemConfigMapper.updateConfigValue(SELECT_START_TIME_KEY, startTime);
        }
        
        // 设置结束时间
        SystemConfig endConfig = systemConfigMapper.selectByConfigKey(SELECT_END_TIME_KEY);
        if (endConfig == null) {
            endConfig = new SystemConfig();
            endConfig.setConfigKey(SELECT_END_TIME_KEY);
            endConfig.setConfigValue(endTime);
            endConfig.setConfigDesc("选课结束时间");
            systemConfigMapper.insertConfig(endConfig);
        } else {
            systemConfigMapper.updateConfigValue(SELECT_END_TIME_KEY, endTime);
        }
    }

    /**
     * 判断当前是否在选课时间段内
     * 需要同时满足：选课总开关开启、当前时间在开始和结束时间之间
     * @return true在时间段内 false不在时间段内
     */
    @Override
    public boolean isInSelectTimeRange() {
        // 首先检查选课总开关
        if (!getGlobalSelectable()) {
            return false;
        }
        
        // 获取选课时间段
        String startTimeStr = getSelectStartTime();
        String endTimeStr = getSelectEndTime();
        
        // 如果未设置时间段，默认允许选课（由总开关控制）
        if (startTimeStr.isEmpty() || endTimeStr.isEmpty()) {
            return true;
        }
        
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr, FORMATTER);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr, FORMATTER);
            
            // 判断当前时间是否在时间段内
            return !now.isBefore(startTime) && !now.isAfter(endTime);
        } catch (Exception e) {
            // 时间解析失败，默认不允许选课
            return false;
        }
    }

    @Override
    public List<SystemConfig> getConfig() {
        return systemConfigMapper.selectAll();
    }

    @Override
    public void update(SystemConfig config) {
        systemConfigMapper.update(config);
    }

    @Override
    public void add(SystemConfig config) {
        systemConfigMapper.insertConfig(config);
    }
}