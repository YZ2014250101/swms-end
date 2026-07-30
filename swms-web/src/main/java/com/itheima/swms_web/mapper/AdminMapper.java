package com.itheima.swms_web.mapper;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface AdminMapper {
    // 查询所有管理员信息
    List<Admin> selectAllAdmin();
    // 根据id查询管理员信息
    Admin selectAdminById(Integer id);
    // 插入管理员信息
    int insertAdmin(Admin admin);
    // 更新管理员信息
    int updateAdmin(Admin admin);
    // 根据id删除管理员信息
    int deleteAdminById(Integer id);
    // 插入学生信息
    int insertStudent(Student student);
    //根据用户名查询管理员（登录校验用）
    Admin selectByUsername(String username);
    //修改密码
    void updatePassword(Integer id, String newPassword);
}