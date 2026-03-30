package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资源表
 * resource_type: video(视频) / article(图文) / quiz(练习)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_resource")
public class    LearnResource extends BaseEntity {

    /** 章节ID */
    private String chapterId;
    /** 资源类型 video/article/quiz */
    private String resourceType;
    /** 资源名称 */
    private String resourceName;
    /** MinIO 文件路径（video 类型用） */
    private String filePath;
    /** 文件大小（字节） */
    private Long fileSize;
    /** 视频时长（秒） */
    private Integer duration;
    /** 富文本内容（article 类型用） */
    private String content;
    /** 关联考试ID（quiz 类型用） */
    private String examId;
    /** 排序号 */
    private Integer sortNo;
}
