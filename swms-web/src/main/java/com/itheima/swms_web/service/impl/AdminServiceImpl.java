package com.itheima.swms_web.service.impl;
import com.itheima.swms_web.entity.Admin;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.mapper.AdminMapper;
import com.itheima.swms_web.service.AdminService;
import com.itheima.swms_web.util.LoginHelper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    @Resource
    private AdminMapper adminMapper;

    @Override
    public List<Admin> findAll() {
        return adminMapper.selectAllAdmin();
    }

    @Override
    public Admin findById(Integer id) {
        return adminMapper.selectAdminById(id);
    }

    @Override
    public void add(Admin admin) {
        adminMapper.insertAdmin(admin);
    }

    // 编辑更新
    @Override
    public void update(Admin admin) {
        adminMapper.updateAdmin(admin);
    }

    @Override
    public void delete(Integer id) {
        adminMapper.deleteAdminById(id);
    }

    // 登录校验
    @Override
    public Admin login(String username, String password) {
        return LoginHelper.login(username, password, adminMapper::selectByUsername);
    }

    @Override
    public void addStudent(Student student) {
        adminMapper.insertStudent(student);
    }

    @Override
    //修改密码（需验证原密码）
    public int changePassword(Integer id, String oldPassword, String newPassword) {
        Admin admin = adminMapper.selectAdminById(id);
        if(admin == null){
            return 0;
        }
        if(!admin.getPassword().equals(oldPassword)){
            return 2;
        }
        adminMapper.updatePassword(id, newPassword);
        return 1;
    }


}