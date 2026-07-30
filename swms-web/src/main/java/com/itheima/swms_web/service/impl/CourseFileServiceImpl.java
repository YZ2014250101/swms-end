package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.CourseFile;
import com.itheima.swms_web.mapper.CourseFileMapper;
import com.itheima.swms_web.service.CourseFileService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CourseFileServiceImpl implements CourseFileService {

    @Resource
    private CourseFileMapper courseFileMapper;

    @Override
    public List<CourseFile> getFileListByCourse(Integer courseId) {
        return courseFileMapper.selectByCourseId(courseId);
    }

    @Override
    public CourseFile getFileById(Integer id) {
        return courseFileMapper.selectById(id);
    }
}