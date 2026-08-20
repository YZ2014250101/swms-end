package com.itheima.swms_web.service.impl;
import com.itheima.swms_web.entity.Student;
import com.itheima.swms_web.mapper.StudentMapper;
import com.itheima.swms_web.service.StudentService;
import com.itheima.swms_web.util.LoginHelper;
import jakarta.annotation.Resource;

import org.apache.poi.ss.usermodel.*;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {
    @Resource
    private StudentMapper studentMapper;

    @Override
    public List<Student> findAll() {
        return studentMapper.selectAllStudent();
    }

    @Override
    public Student findById(Integer id) {
        return studentMapper.selectStudentById(id);
    }

    @Override
    public void add(Student student) {
        studentMapper.insertStudent(student);
    }

    // 编辑更新
    @Override
    public void update(Student student) {
        studentMapper.updateStudent(student);
    }

    @Override
    public void delete(Integer id) {
        studentMapper.deleteStudentById(id);
    }

    // 登录校验
    @Override
    public Student login(String username, String password) {
        return LoginHelper.login(username, password, studentMapper::selectByUsername);
    }

    // 注册
    @Override
    public int register(Student student) {
        return studentMapper.insertStudent(student);
    }

    @Override
    public Student getByStudentId(String studentId) {
        return studentMapper.selectByStudentId(studentId);
    }

    @Override
    public Student getByUsername(String username) {
        return studentMapper.selectByUsername(username);
    }

    @Override
    //启用/禁用学生账号
    public void updateStuStatus(Integer id,Integer status){
        studentMapper.updateStuStatus(id, status);
    }

    @Override
    //重置密码，统一初始密码123456
    public void resetStuPwd(Integer id,String initPassword){
        studentMapper.resetStuPwd(id, initPassword);
    }

    @Override
    //修改密码（需验证原密码）  
    public int changePassword(Integer id, String oldPassword, String newPassword) {
        Student student = studentMapper.selectStudentById(id);
        if(student == null){
            return 0;
        }
        if(!student.getPassword().equals(oldPassword)){
            return 2;
        }
        studentMapper.updatePassword(id, newPassword);
        return 1;
    }

    @Override
    //批量导入学生
    public int importExcel(MultipartFile file) throws Exception {
        List<Student> saveList = new ArrayList<>();
        InputStream is = file.getInputStream();
        Workbook workbook = WorkbookFactory.create(is);
        Sheet sheet = workbook.getSheetAt(0);

        // 从第1行开始，跳过表头第0行
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if(row == null) continue;

            Cell cellStuId = row.getCell(0);
            Cell cellName = row.getCell(1);
            Cell cellGender = row.getCell(2);

            // ✅全部使用工具方法读取，禁止直接调用 getStringCellValue()
            String studentId = getCellValue(cellStuId);
            String name = getCellValue(cellName);
            String gender = getCellValue(cellGender);

            // 学号为空跳过该行
            if(studentId.isBlank()){
                continue;
            }

            Student stu = new Student();
            stu.setStudentId(studentId);
            stu.setUsername(studentId);
            stu.setName(name);
            stu.setGender(gender);
            stu.setPassword("123456");
            stu.setStatus(1);
            saveList.add(stu);
        }
        workbook.close();
        is.close();

        if(!saveList.isEmpty()){
            studentMapper.insertBatch(saveList);
        }
        return saveList.size();
    }
    
    @Override
    //根据姓名查询学生
    public List<Student> findByName(String name) {
        return studentMapper.selectByName(name);
    }

    // 单元格通用读取工具方法，放在同一个类里
    public static String getCellValue(Cell cell){
        if(cell == null){
            return "";
        }
        return switch (cell.getCellType()){
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)){
                    yield cell.getDateCellValue().toString();
                }else {
                    //学号转为long，避免小数
                    yield String.valueOf((long)cell.getNumericCellValue());
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

}