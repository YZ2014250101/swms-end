package com.itheima.swms_web.service;
import com.itheima.swms_web.entity.Student;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;
public interface StudentService {
    List<Student> findAll();
    Student findById(Integer id);
    void add(Student student);
    void update(Student student);
    void delete(Integer id);
    // 登录、注册
    Student login(String username, String password);
    int register(Student student);
    // 根据学号查重
    Student getByStudentId(String studentId);
    // 根据账号查重
    Student getByUsername(String username);
    //启用/禁用学生账号
    void updateStuStatus(Integer id,Integer status);
    //重置密码，统一初始密码123456
    void resetStuPwd(Integer id,String initPassword);
    //修改密码（需验证原密码）
    int changePassword(Integer id, String oldPassword, String newPassword);
    //excel导入名单
    int importExcel(MultipartFile file) throws Exception;
    //根据姓名查询学生
    List<Student> findByName(String name);
}