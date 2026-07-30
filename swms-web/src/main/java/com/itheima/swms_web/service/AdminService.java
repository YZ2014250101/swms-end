package com.itheima.swms_web.service;
import java.util.List;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.entity.Student;


public interface AdminService {
    List<Admin> findAll();
    //根据id查询管理员
    Admin findById(Integer id);
    void add(Admin admin);
    void update(Admin admin);
    void delete(Integer id);
    // 登录
    Admin login(String username, String password);
    //添加学生
    void addStudent(Student student);
    //修改密码（需验证原密码）
    int changePassword(Integer id, String oldPassword, String newPassword);

}
