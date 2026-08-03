package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Semester;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 学期数据访问接口
 * 提供学期的增删改查操作
 */
@Mapper
public interface SemesterMapper {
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
    void insert(Semester semester);

    /**
     * 更新学期信息
     * @param semester 学期对象
     */
    void update(Semester semester);

    /**
     * 删除学期
     * @param id 学期ID
     */
    void deleteById(Integer id);

    /**
     * 设置当前学期（将所有学期的is_current设为0）
     */
    void resetCurrent();

    /**
     * 设置指定学期为当前学期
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
     * 将所有学期的成绩录入开关设为0
     */
    void resetGradeInput();

    /**
     * 设置指定学期的成绩录入开关为指定值
     * @param id 学期ID
     * @param enabled 0关闭 1开启
     */
    void setGradeInputEnabled(@org.apache.ibatis.annotations.Param("id") Integer id,
                              @org.apache.ibatis.annotations.Param("enabled") Integer enabled);

    /**
     * 查询成绩录入开关已开启的学期
     * @return 成绩录入开关已开启的学期对象，没有则返回null
     */
    Semester findGradeInputSemester();
}