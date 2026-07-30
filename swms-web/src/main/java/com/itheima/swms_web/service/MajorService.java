package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Major;
import java.util.List;

public interface MajorService {
    List<Major> findAll();
    List<Major> findByDepartmentId(Integer departmentId);
    Major findById(Integer id);
    void add(Major major);
    void update(Major major);
    void delete(Integer id);
}
