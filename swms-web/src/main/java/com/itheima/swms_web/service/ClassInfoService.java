package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.ClassInfo;
import java.util.List;

public interface ClassInfoService {
    List<ClassInfo> findAll();
    List<ClassInfo> findByMajorId(Integer majorId);
    ClassInfo findById(Integer id);
    void add(ClassInfo classInfo);
    void update(ClassInfo classInfo);
    void delete(Integer id);
}
