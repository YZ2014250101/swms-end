package com.itheima.swms_web.entity;

import lombok.Data;

/**
 * 课程文件实体类
 * 存储课程相关的上传文件信息，如教学资料、课件等
 */
@Data
public class CourseFile {
    private Integer id;
    private Integer courseId;
    private String fileName;
    private String savePath;
    private String fileType;
    private String uploadTime;
}
