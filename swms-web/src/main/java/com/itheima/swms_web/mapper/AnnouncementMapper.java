package com.itheima.swms_web.mapper;

import com.itheima.swms_web.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告数据访问接口
 */
@Mapper
public interface AnnouncementMapper {
    
    /**
     * 查询所有公告（关联分类和发布人信息）
     */
    List<Announcement> selectAll();
    
    /**
     * 根据ID查询公告
     */
    Announcement selectById(Integer id);
    
    /**
     * 根据分类ID查询公告
     */
    List<Announcement> selectByCategoryId(Integer categoryId);
    
    /**
     * 根据状态查询公告
     */
    List<Announcement> selectByStatus(Integer status);
    
    /**
     * 查询待审核的公告
     */
    List<Announcement> selectPendingReview();
    
    /**
     * 查询已发布的公告（按置顶和发布时间排序）
     */
    List<Announcement> selectPublished();
    
    /**
     * 根据发布人ID查询公告
     */
    List<Announcement> selectByPublisherId(@Param("publisherId") Integer publisherId, 
                                           @Param("publisherRole") String publisherRole);
    
    /**
     * 根据课程ID查询公告（课程公告）
     */
    List<Announcement> selectByCourseId(Integer courseId);
    
    /**
     * 条件查询公告
     */
    List<Announcement> selectByCondition(@Param("categoryId") Integer categoryId,
                                         @Param("status") Integer status,
                                         @Param("keyword") String keyword);
    
    /**
     * 新增公告
     */
    int insert(Announcement announcement);
    
    /**
     * 修改公告
     */
    int update(Announcement announcement);
    
    /**
     * 删除公告
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除公告
     */
    int deleteByIds(List<Integer> ids);
    
    /**
     * 更新公告状态
     */
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status, @Param("rejectReason") String rejectReason);
    
    /**
     * 更新置顶状态
     */
    int updateTop(@Param("id") Integer id, @Param("isTop") Integer isTop);
}
