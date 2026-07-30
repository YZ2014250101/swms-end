package com.itheima.swms_web.service.impl;
import com.itheima.swms_web.entity.Course;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.entity.Teacher;
import com.itheima.swms_web.mapper.TeacherMapper;
import com.itheima.swms_web.service.TeacherService;
import com.itheima.swms_web.util.LoginHelper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    @Resource
    private TeacherMapper teacherMapper;

    @Override
    public List<Teacher> findAll() {
        return teacherMapper.selectAllTeachers();
    }

    @Override
    public Teacher findById(Integer id) {
        return teacherMapper.selectTeacherById(id);
    }

    @Override
    public void add(Teacher teacher) {
        teacherMapper.insertTeacher(teacher);
    }

    // 编辑更新
    @Override
    public void update(Teacher teacher) {
        teacherMapper.updateTeacher(teacher);
    }

    @Override
    public void delete(Integer id) {
        teacherMapper.deleteTeacherById(id);
    }

    // 登录校验
    @Override
    public Teacher login(String username, String password) {
        return LoginHelper.login(username, password, teacherMapper::selectByUsername);
    }

    @Override
    public Teacher register(Teacher teacher) {
        // 检查用户名是否已存在
        if(teacherMapper.selectByUsername(teacher.getUsername()) != null){
            return null;
        }
        // 创建新的教师对象并保存到数据库
        Teacher newTeacher = new Teacher();
        newTeacher.setUsername(teacher.getUsername());
        newTeacher.setPassword(teacher.getPassword());
        newTeacher.setTeacherId(teacher.getTeacherId());
        newTeacher.setName(teacher.getName());
        newTeacher.setAge(teacher.getAge());
        newTeacher.setGender(teacher.getGender());
        newTeacher.setDepartment(teacher.getDepartment());
        teacherMapper.insertTeacher(newTeacher);
        return newTeacher; // 返回新注册的教师对象
    }   

    @Override
    public List<Course> getMyCourseList(Integer teacherId) {
        return teacherMapper.selectMyCourse(teacherId);
    }

    @Override
    public List<Student> getStudentListByCourse(Integer courseId) {
        return teacherMapper.selectStudentByCourseId(courseId);
    }    

    @Override
    public void deleteStudent(Integer studentId, Integer courseId){
        teacherMapper.deleteStudent(studentId,courseId);
    }

    @Override
    //启用/禁用教师账号
    public void updateTeaStatus(Integer id,Integer status){
        teacherMapper.updateTeaStatus(id, status);        
    }

    @Override
    //重置密码，统一初始密码123456
    public void resetTeaPwd(Integer id,String initPassword){
        teacherMapper.resetTeaPwd(id, initPassword);
    }

    @Override
    //修改密码（需验证原密码）
    public int changePassword(Integer id, String oldPassword, String newPassword) {
        Teacher teacher = teacherMapper.selectTeacherById(id);
        if(teacher == null){
            return 0;
        }
        if(!teacher.getPassword().equals(oldPassword)){
            return 2;
        }
        teacherMapper.updatePassword(id, newPassword);
        return 1;
    }

}
