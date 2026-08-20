package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentMapper {
    // 查询所有学生信息
    List<Student> selectAllStudent();
    // 根据id查询学生信息
    Student selectStudentById(Integer id);
    // 插入学生信息
    int insertStudent(Student student);
    // 更新学生信息
    int updateStudent(Student student);
    // 根据id删除学生信息
    int deleteStudentById(Integer id);
    //更新对应学生id的帐号状态
    void updateStuStatus(Integer id,Integer status);
    //初始化对应id学生账号的密码
    void resetStuPwd(Integer id,String initPassword);
    //批量导入
    void insertBatch(@Param("list") List<Student> list);
    //根据用户名查询学生（登录校验用）
    Student selectByUsername(String username);
    //根据学号查询学生（注册查重用）
    Student selectByStudentId(String studentId);
    //修改密码
    void updatePassword(Integer id, String newPassword);
    //根据姓名查询学生
    List<Student> selectByName(String name);
}