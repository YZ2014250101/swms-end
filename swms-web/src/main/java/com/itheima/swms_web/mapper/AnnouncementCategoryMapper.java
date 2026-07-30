package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.AnnouncementCategory;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 公告分类数据访问接口
 */
@Mapper
public interface AnnouncementCategoryMapper {
    
    /**
     * 查询所有公告分类
     */
    List<AnnouncementCategory> selectAll();
    
    /**
     * 根据ID查询公告分类
     */
    AnnouncementCategory selectById(Integer id);
    
    /**
     * 新增公告分类
     */
    int insert(AnnouncementCategory category);
    
    /**
     * 修改公告分类
     */
    int update(AnnouncementCategory category);
    
    /**
     * 删除公告分类
     */
    int deleteById(Integer id);
    
    /**
     * 查询启用的公告分类
     */
    List<AnnouncementCategory> selectActive();
}
