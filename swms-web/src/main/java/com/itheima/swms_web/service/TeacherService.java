package com.itheima.swms_web.service;
import java.util.List;

import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;


public interface TeacherService {
    List<Teacher> findAll();
    //根据id查询教师
    Teacher findById(Integer id);
    void add(Teacher teacher);
    void update(Teacher teacher);
    void delete(Integer id);
    // 登录、注册
    Teacher login(String username, String password);
    Teacher register(Teacher teacher);
    // 获取教师授课课程列表
    List<Course> getMyCourseList(Integer teacherId);
    // 根据课程查询选课学生
    List<Student> getStudentListByCourse(Integer courseId);
    // 删除选了你这门课的学生
    void deleteStudent(Integer studentId, Integer courseId);
    //启用/禁用教师账号
    void updateTeaStatus(Integer id,Integer status);
    //重置密码，统一初始密码123456
    void resetTeaPwd(Integer id,String initPassword);
    //修改密码（需验证原密码）
    int changePassword(Integer id, String oldPassword, String newPassword);
}
