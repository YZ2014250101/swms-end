package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.SystemLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SystemLogMapper {
    List<SystemLog> selectAll();
    List<SystemLog> selectByType(@Param("type") String type);
    List<SystemLog> selectByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    int insert(SystemLog log);
    int deleteAll();
}
