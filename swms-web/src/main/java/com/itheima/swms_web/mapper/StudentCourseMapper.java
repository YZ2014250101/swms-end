package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.StudentCourse;
import com.itheima.swms_web.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;


@Mapper
public interface StudentCourseMapper {
    // 学生选课，插入中间表
    int insert(StudentCourse sc);
    // 退选，删除记录
    int deleteByStuAndCourse(Integer studentId, Integer courseId);
    // 查询学生所有已选课程
    List<Course> selectSelectedCourseByStudentId(Integer studentId);
    // 查询学生是否已经选过该课程
    StudentCourse findByStuAndCourse(Integer studentId, Integer courseId);
    // 统计有选课记录的学生数量
    int countDistinctStudents();
}