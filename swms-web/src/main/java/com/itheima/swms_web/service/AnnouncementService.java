package com.itheima.swms_web.service;

import com.itheima.swms_web.entity.Announcement;
import java.util.List;

/**
 * 公告服务接口
 */
public interface AnnouncementService {
    
    /**
     * 查询所有公告
     */
    List<Announcement> findAll();
    
    /**
     * 根据ID查询公告
     */
    Announcement findById(Integer id);
    
    /**
     * 根据分类ID查询公告
     */
    List<Announcement> findByCategoryId(Integer categoryId);
    
    /**
     * 根据状态查询公告
     */
    List<Announcement> findByStatus(Integer status);
    
    /**
     * 查询待审核的公告
     */
    List<Announcement> findPendingReview();
    
    /**
     * 查询已发布的公告
     */
    List<Announcement> findPublished();
    
    /**
     * 根据发布人查询公告
     */
    List<Announcement> findByPublisher(Integer publisherId, String publisherRole);
    
    /**
     * 根据课程ID查询公告
     */
    List<Announcement> findByCourseId(Integer courseId);
    
    /**
     * 条件查询公告
     */
    List<Announcement> findByCondition(Integer categoryId, Integer status, String keyword);
    
    /**
     * 新增公告
     */
    void add(Announcement announcement);
    
    /**
     * 修改公告
     */
    void update(Announcement announcement);
    
    /**
     * 删除公告
     */
    void delete(Integer id);
    
    /**
     * 批量删除公告
     */
    void deleteBatch(List<Integer> ids);
    
    /**
     * 审核通过公告
     */
    void approve(Integer id);
    
    /**
     * 审核驳回公告
     */
    void reject(Integer id, String rejectReason);
    
    /**
     * 设置/取消置顶
     */
    void toggleTop(Integer id, Integer isTop);
    
    /**
     * 下架公告
     */
    void offline(Integer id);
    void online(Integer id);
}
