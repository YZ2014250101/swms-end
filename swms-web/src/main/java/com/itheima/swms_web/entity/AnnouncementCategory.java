package com.itheima.swms_web.entity;

import lombok.Data;

/**
 * 公告分类实体类
 * 存储公告的分类信息
 */
@Data
public class AnnouncementCategory {
    private Integer id;         // 主键ID
    private String name;        // 分类名称
    private String description; // 分类描述
    private Integer sortOrder;  // 排序顺序
    private Integer status;     // 状态：0禁用 1启用
}
