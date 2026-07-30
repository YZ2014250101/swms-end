package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;


@Mapper
public interface CourseMapper {
    // 查询所有课程（管理员、学生查看全部可选）
    List<Course> selectAllCourse();
    // 根据教师id查询授课课程
    List<Course> selectCoursesByTeacherId(Integer teacherId);
    // 根据学生ID查询已选课程
    List<Course> selectSelectedCoursesByStudentId(Integer studentId);
    // 根据课程id查询课程信息
    Course selectCourseById(Integer id);
    // 新增课程
    int insertCourse(Course course);
    // 修改课程
    int updateCourse(Course course);
    // 删除课程
    int deleteCourseById(Integer id);
    // 选课人数 +1
    int incSelectedNum(Integer courseId);
    // 退选人数 -1
    int decSelectedNum(Integer courseId);
    // 更新选课开关状态
    void updateSelectable(Integer id, Integer selectable);
    // 更新课程考试时间
    void updateExamTime(Integer id, String examStartTime, String examEndTime);
}