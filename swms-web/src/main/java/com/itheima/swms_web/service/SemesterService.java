package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Semester;

import java.util.List;

/**
 * 学期服务接口
 * 提供学期管理功能，包括学期的创建、编辑、状态切换等
 */
public interface SemesterService {
    /**
     * 查询所有学期列表
     * @return 学期列表
     */
    List<Semester> findAll();

    /**
     * 根据ID查询学期
     * @param id 学期ID
     * @return 学期对象
     */
    Semester findById(Integer id);

    /**
     * 查询当前学期
     * @return 当前学期对象
     */
    Semester findCurrent();

    /**
     * 新增学期
     * @param semester 学期对象
     */
    void add(Semester semester);

    /**
     * 更新学期信息
     * @param semester 学期对象
     */
    void update(Semester semester);

    /**
     * 删除学期
     * @param id 学期ID
     */
    void delete(Integer id);

    /**
     * 设置当前学期
     * @param id 学期ID
     */
    void setCurrent(Integer id);

    /**
     * 更新学期状态
     * @param id 学期ID
     * @param status 状态：0开学 1期中 2期末 3放假
     */
    void updateStatus(Integer id, Integer status);

    /**
     * 获取状态名称
     * @param status 状态码
     * @return 状态名称
     */
    String getStatusName(Integer status);

    /**
     * 开启/关闭指定学期的成绩录入功能
     * 同一时间只允许一个学期开启成绩录入
     * @param id 学期ID
     * @param enabled 0关闭 1开启
     */
    void setGradeInputEnabled(Integer id, Integer enabled);

    /**
     * 查询成绩录入开关已开启的学期
     * @return 成绩录入开关已开启的学期对象，没有则返回null
     */
    Semester findGradeInputSemester();

    /**
     * 判断当前是否允许成绩录入
     * @return true允许 false不允许
     */
    boolean isGradeInputEnabled();
}