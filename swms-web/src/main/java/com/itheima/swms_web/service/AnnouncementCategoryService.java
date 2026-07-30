package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.AnnouncementCategory;
import java.util.List;

/**
 * 公告分类服务接口
 */
public interface AnnouncementCategoryService {
    
    /**
     * 查询所有公告分类
     */
    List<AnnouncementCategory> findAll();
    
    /**
     * 查询启用的公告分类
     */
    List<AnnouncementCategory> findActive();
    
    /**
     * 根据ID查询公告分类
     */
    AnnouncementCategory findById(Integer id);
    
    /**
     * 新增公告分类
     */
    void add(AnnouncementCategory category);
    
    /**
     * 修改公告分类
     */
    void update(AnnouncementCategory category);
    
    /**
     * 删除公告分类
     */
    void delete(Integer id);
}
