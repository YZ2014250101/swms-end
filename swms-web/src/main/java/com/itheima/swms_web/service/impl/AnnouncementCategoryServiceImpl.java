package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.AnnouncementCategory;
import com.itheima.swms_web.mapper.AnnouncementCategoryMapper;
import com.itheima.swms_web.service.AnnouncementCategoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 公告分类服务实现类
 */
@Service
public class AnnouncementCategoryServiceImpl implements AnnouncementCategoryService {
    
    @Resource
    private AnnouncementCategoryMapper categoryMapper;
    
    @Override
    public List<AnnouncementCategory> findAll() {
        return categoryMapper.selectAll();
    }
    
    @Override
    public List<AnnouncementCategory> findActive() {
        return categoryMapper.selectActive();
    }
    
    @Override
    public AnnouncementCategory findById(Integer id) {
        return categoryMapper.selectById(id);
    }
    
    @Override
    @Transactional
    public void add(AnnouncementCategory category) {
        // 设置默认状态为启用
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        // 设置默认排序为最后
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        categoryMapper.insert(category);
    }
    
    @Override
    @Transactional
    public void update(AnnouncementCategory category) {
        categoryMapper.update(category);
    }
    
    @Override
    @Transactional
    public void delete(Integer id) {
        categoryMapper.deleteById(id);
    }
}
