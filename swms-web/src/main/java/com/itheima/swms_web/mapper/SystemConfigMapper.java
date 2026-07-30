package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SystemConfigMapper {
    SystemConfig selectByConfigKey(String configKey);
    void updateConfigValue(String configKey, String configValue);
    void insertConfig(SystemConfig config);
    List<SystemConfig> selectAll();
    void update(SystemConfig config);
}