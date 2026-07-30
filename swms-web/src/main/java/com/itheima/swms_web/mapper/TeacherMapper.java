package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TeacherMapper {
    // 查询所有教师信息
    List<Teacher> selectAllTeachers();
    // 根据id查询教师信息
    Teacher selectTeacherById(Integer id);
    // 插入教师信息
    int insertTeacher(Teacher teacher);
    // 更新教师信息
    int updateTeacher(Teacher teacher);
    // 根据id删除教师信息
    int deleteTeacherById(Integer id);
    // 根据教师ID 查询自己所有授课课程
    List<Course> selectMyCourse(Integer teacherId);
    // 根据课程ID 查询该课程的选课学生名单
    List<Student> selectStudentByCourseId(Integer courseId);
    //根据学生ID 删除选了该门课的学生
    void deleteStudent(Integer studentId, Integer courseId);
    //更新教师账号状态
    void updateTeaStatus(Integer id,Integer status);
    //重置教师账号密码
    void resetTeaPwd(Integer id,String initPassword);
    //根据用户名查询教师（登录校验用）
    Teacher selectByUsername(String username);
    //修改密码
    void updatePassword(Integer id, String newPassword);
}