package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.ClassInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ClassInfoMapper {
    List<ClassInfo> selectAll();
    List<ClassInfo> selectByMajorId(Integer majorId);
    ClassInfo selectById(Integer id);
    int insert(ClassInfo classInfo);
    int update(ClassInfo classInfo);
    int deleteById(Integer id);
}
