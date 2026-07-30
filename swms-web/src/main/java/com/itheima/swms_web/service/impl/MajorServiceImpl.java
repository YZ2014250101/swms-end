package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Major;
import com.itheima.swms_web.mapper.MajorMapper;
import com.itheima.swms_web.service.MajorService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MajorServiceImpl implements MajorService {
    @Resource
    private MajorMapper majorMapper;

    @Override
    public List<Major> findAll() { return majorMapper.selectAll(); }
    @Override
    public List<Major> findByDepartmentId(Integer departmentId) { return majorMapper.selectByDepartmentId(departmentId); }
    @Override
    public Major findById(Integer id) { return majorMapper.selectById(id); }
    @Override
    @Transactional
    public void add(Major major) { majorMapper.insert(major); }
    @Override
    @Transactional
    public void update(Major major) { majorMapper.update(major); }
    @Override
    @Transactional
    public void delete(Integer id) { majorMapper.deleteById(id); }
}
