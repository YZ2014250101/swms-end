package com.itheima.swms_web.service;
import java.util.List;
import com.itheima.swms_web.entity.CourseFile;

public interface CourseFileService {
    List<CourseFile> getFileListByCourse(Integer courseId);
    CourseFile getFileById(Integer id);
}