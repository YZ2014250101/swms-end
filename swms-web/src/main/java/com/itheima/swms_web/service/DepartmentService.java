package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Department;
import java.util.List;

public interface DepartmentService {
    List<Department> findAll();
    Department findById(Integer id);
    void add(Department department);
    void update(Department department);
    void delete(Integer id);
}
