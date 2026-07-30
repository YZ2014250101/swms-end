package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Department;
import com.itheima.swms_web.mapper.DepartmentMapper;
import com.itheima.swms_web.service.DepartmentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {
    @Resource
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> findAll() { return departmentMapper.selectAll(); }
    @Override
    public Department findById(Integer id) { return departmentMapper.selectById(id); }
    @Override
    @Transactional
    public void add(Department department) { departmentMapper.insert(department); }
    @Override
    @Transactional
    public void update(Department department) { departmentMapper.update(department); }
    @Override
    @Transactional
    public void delete(Integer id) { departmentMapper.deleteById(id); }
}
