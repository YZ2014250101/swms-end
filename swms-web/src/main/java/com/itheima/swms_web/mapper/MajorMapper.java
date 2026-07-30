package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface MajorMapper {
    List<Major> selectAll();
    List<Major> selectByDepartmentId(Integer departmentId);
    Major selectById(Integer id);
    int insert(Major major);
    int update(Major major);
    int deleteById(Integer id);
}
