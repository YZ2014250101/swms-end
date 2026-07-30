package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.CourseFile;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CourseFileMapper {
    // 查询某一门课程全部资料
    List<CourseFile> selectByCourseId(Integer courseId);
    // 根据id查询单个文件（下载用）
    CourseFile selectById(Integer id);
}