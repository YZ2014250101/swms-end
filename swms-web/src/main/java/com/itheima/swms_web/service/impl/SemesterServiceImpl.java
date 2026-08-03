package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Semester;
import com.itheima.swms_web.mapper.SemesterMapper;
import com.itheima.swms_web.service.SemesterService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 学期服务实现类
 * 实现学期管理功能，包括学期的创建、编辑、状态切换等
 */
@Service
public class SemesterServiceImpl implements SemesterService {

    // 学期数据访问对象
    @Resource
    private SemesterMapper semesterMapper;

    /**
     * 查询所有学期列表
     * @return 学期列表
     */
    @Override
    public List<Semester> findAll() {
        List<Semester> list = semesterMapper.findAll();
        // 为每个学期设置状态名称
        for (Semester semester : list) {
            semester.setStatusName(getStatusName(semester.getStatus()));
        }
        return list;
    }

    /**
     * 根据ID查询学期
     * @param id 学期ID
     * @return 学期对象
     */
    @Override
    public Semester findById(Integer id) {
        Semester semester = semesterMapper.findById(id);
        if (semester != null) {
            semester.setStatusName(getStatusName(semester.getStatus()));
        }
        return semester;
    }

    /**
     * 查询当前学期
     * @return 当前学期对象
     */
    @Override
    public Semester findCurrent() {
        Semester semester = semesterMapper.findCurrent();
        if (semester != null) {
            semester.setStatusName(getStatusName(semester.getStatus()));
        }
        return semester;
    }

    /**
     * 新增学期
     * @param semester 学期对象
     */
    @Override
    public void add(Semester semester) {
        // 检查数据库中是否已有学期
        List<Semester> existingList = semesterMapper.findAll();
        boolean hasCurrent = false;
        for (Semester s : existingList) {
            if (s.getIsCurrent() != null && s.getIsCurrent() == 1) {
                hasCurrent = true;
                break;
            }
        }
        
        // 如果设为当前学期，或者是第一个学期，则设为当前学期
        boolean setAsCurrent = (semester.getIsCurrent() != null && semester.getIsCurrent() == 1) 
                              || (!hasCurrent && existingList.isEmpty());
        
        if (setAsCurrent) {
            semesterMapper.resetCurrent();
            semester.setIsCurrent(1);
        } else {
            // 否则设为非当前
            semester.setIsCurrent(0);
        }
        
        // 设置默认状态为开学
        if (semester.getStatus() == null) {
            semester.setStatus(0);
        }
        semesterMapper.insert(semester);
    }

    /**
     * 更新学期信息
     * @param semester 学期对象
     */
    @Override
    public void update(Semester semester) {
        semesterMapper.update(semester);
    }

    /**
     * 删除学期
     * @param id 学期ID
     */
    @Override
    public void delete(Integer id) {
        semesterMapper.deleteById(id);
    }

    /**
     * 设置当前学期
     * 使用事务保证数据一致性
     * @param id 学期ID
     */
    @Override
    @Transactional
    public void setCurrent(Integer id) {
        // 先将所有学期设为非当前
        semesterMapper.resetCurrent();
        // 再将指定学期设为当前
        semesterMapper.setCurrent(id);
    }

    /**
     * 更新学期状态
     * @param id 学期ID
     * @param status 状态：0开学 1期中 2期末 3放假
     */
    @Override
    public void updateStatus(Integer id, Integer status) {
        semesterMapper.updateStatus(id, status);
    }

    /**
     * 获取状态名称
     * @param status 状态码
     * @return 状态名称
     */
    @Override
    public String getStatusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "开学";
            case 1:
                return "期中";
            case 2:
                return "期末";
            case 3:
                return "放假";
            default:
                return "未知";
        }
    }

    /**
     * 开启/关闭指定学期的成绩录入功能
     * 同一时间只允许一个学期开启成绩录入
     * @param id 学期ID
     * @param enabled 0关闭 1开启
     */
    @Override
    @Transactional
    public void setGradeInputEnabled(Integer id, Integer enabled) {
        // 先关闭所有学期的成绩录入开关
        semesterMapper.resetGradeInput();
        // 如果是开启，再设置指定学期的开关为1
        if (enabled != null && enabled == 1) {
            semesterMapper.setGradeInputEnabled(id, 1);
        }
    }

    /**
     * 查询成绩录入开关已开启的学期
     * @return 成绩录入开关已开启的学期对象，没有则返回null
     */
    @Override
    public Semester findGradeInputSemester() {
        Semester semester = semesterMapper.findGradeInputSemester();
        if (semester != null) {
            semester.setStatusName(getStatusName(semester.getStatus()));
        }
        return semester;
    }

    /**
     * 判断当前是否允许成绩录入
     * @return true允许 false不允许
     */
    @Override
    public boolean isGradeInputEnabled() {
        return semesterMapper.findGradeInputSemester() != null;
    }
}