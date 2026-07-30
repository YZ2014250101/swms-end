package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.ClassInfo;
import com.itheima.swms_web.mapper.ClassInfoMapper;
import com.itheima.swms_web.service.ClassInfoService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClassInfoServiceImpl implements ClassInfoService {
    @Resource
    private ClassInfoMapper classInfoMapper;

    @Override
    public List<ClassInfo> findAll() { return classInfoMapper.selectAll(); }
    @Override
    public List<ClassInfo> findByMajorId(Integer majorId) { return classInfoMapper.selectByMajorId(majorId); }
    @Override
    public ClassInfo findById(Integer id) { return classInfoMapper.selectById(id); }
    @Override
    @Transactional
    public void add(ClassInfo classInfo) { classInfoMapper.insert(classInfo); }
    @Override
    @Transactional
    public void update(ClassInfo classInfo) { classInfoMapper.update(classInfo); }
    @Override
    @Transactional
    public void delete(Integer id) { classInfoMapper.deleteById(id); }
}
