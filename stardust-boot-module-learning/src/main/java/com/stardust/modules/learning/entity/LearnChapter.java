package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 章节表（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_chapter")
public class LearnChapter extends BaseEntity {

    /** 课程ID */
    private String courseId;
    /** 父章节ID（"0"为根节点） */
    private String parentId;
    /** 章节名称 */
    private String chapterName;
    /** 排序号 */
    private Integer sortNo;

    /** 子章节 */
    @TableField(exist = false)
    private List<LearnChapter> children;
    /** 资源列表 */
    @TableField(exist = false)
    private List<LearnResource> resources;
}
