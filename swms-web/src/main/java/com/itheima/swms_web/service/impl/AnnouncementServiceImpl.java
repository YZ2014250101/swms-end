package com.itheima.swms_web.service.impl;

import com.itheima.swms_web.entity.Announcement;
import com.itheima.swms_web.mapper.AnnouncementMapper;
import com.itheima.swms_web.service.AnnouncementService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 公告服务实现类
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {
    
    @Resource
    private AnnouncementMapper announcementMapper;
    
    @Override
    public List<Announcement> findAll() {
        return announcementMapper.selectAll();
    }
    
    @Override
    public Announcement findById(Integer id) {
        return announcementMapper.selectById(id);
    }
    
    @Override
    public List<Announcement> findByCategoryId(Integer categoryId) {
        return announcementMapper.selectByCategoryId(categoryId);
    }
    
    @Override
    public List<Announcement> findByStatus(Integer status) {
        return announcementMapper.selectByStatus(status);
    }
    
    @Override
    public List<Announcement> findPendingReview() {
        return announcementMapper.selectPendingReview();
    }
    
    @Override
    public List<Announcement> findPublished() {
        return announcementMapper.selectPublished();
    }
    
    @Override
    public List<Announcement> findByPublisher(Integer publisherId, String publisherRole) {
        return announcementMapper.selectByPublisherId(publisherId, publisherRole);
    }
    
    @Override
    public List<Announcement> findByCourseId(Integer courseId) {
        return announcementMapper.selectByCourseId(courseId);
    }
    
    @Override
    public List<Announcement> findByCondition(Integer categoryId, Integer status, String keyword) {
        return announcementMapper.selectByCondition(categoryId, status, keyword);
    }
    
    @Override
    @Transactional
    public void add(Announcement announcement) {
        // 设置默认状态为待审核（教师发布）或已发布（管理员发布）
        if ("admin".equals(announcement.getPublisherRole())) {
            announcement.setStatus(1); // 管理员直接发布
            announcement.setIsTop(0);
        } else {
            announcement.setStatus(0); // 教师需审核
            announcement.setIsTop(0);
        }
        announcementMapper.insert(announcement);
    }
    
    @Override
    @Transactional
    public void update(Announcement announcement) {
        announcementMapper.update(announcement);
    }
    
    @Override
    @Transactional
    public void delete(Integer id) {
        announcementMapper.deleteById(id);
    }
    
    @Override
    @Transactional
    public void deleteBatch(List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            announcementMapper.deleteByIds(ids);
        }
    }
    
    @Override
    @Transactional
    public void approve(Integer id) {
        // 审核通过，状态变为已发布
        announcementMapper.updateStatus(id, 1, null);
    }
    
    @Override
    @Transactional
    public void reject(Integer id, String rejectReason) {
        // 审核驳回，状态变为已驳回，记录驳回原因
        announcementMapper.updateStatus(id, 2, rejectReason);
    }
    
    @Override
    @Transactional
    public void toggleTop(Integer id, Integer isTop) {
        // 设置或取消置顶
        announcementMapper.updateTop(id, isTop);
    }
    
    @Override
    @Transactional
    public void offline(Integer id) {
        announcementMapper.updateStatus(id, 3, null);
    }

    @Override
    @Transactional
    public void online(Integer id) {
        announcementMapper.updateStatus(id, 1, null);
    }
}
