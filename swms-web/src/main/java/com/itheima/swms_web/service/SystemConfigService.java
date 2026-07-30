package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.SystemConfig;
import java.util.List;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {
    /**
     * 获取选课总开关状态
     * @return true开启 false关闭
     */
    boolean getGlobalSelectable();
    
    /**
     * 设置选课总开关状态
     * @param enabled true开启 false关闭
     */
    void setGlobalSelectable(boolean enabled);
    
    /**
     * 获取选课开始时间
     * @return 开始时间字符串，格式：yyyy-MM-dd HH:mm:ss
     */
    String getSelectStartTime();
    
    /**
     * 获取选课结束时间
     * @return 结束时间字符串，格式：yyyy-MM-dd HH:mm:ss
     */
    String getSelectEndTime();
    
    /**
     * 设置选课时间段
     * @param startTime 开始时间，格式：yyyy-MM-dd HH:mm:ss
     * @param endTime 结束时间，格式：yyyy-MM-dd HH:mm:ss
     */
    void setSelectTimeRange(String startTime, String endTime);
    
    /**
     * 判断当前是否在选课时间段内
     * @return true在时间段内 false不在时间段内
     */
    boolean isInSelectTimeRange();

    /**
     * 获取所有系统配置
     */
    List<SystemConfig> getConfig();

    /**
     * 更新系统配置
     */
    void update(SystemConfig config);

    /**
     * 新增系统配置
     */
    void add(SystemConfig config);
}