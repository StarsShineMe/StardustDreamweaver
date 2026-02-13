package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 课程表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_course")
public class LearnCourse extends BaseEntity {

    /** 课程名称 */
    private String courseName;
    /** 课程描述 */
    private String description;
    /** 封面图片路径 */
    private String coverImage;
    /** 教师ID */
    private String teacherId;
    /** 课程分类 */
    private String category;
    /** 课程类型 group(班级)/public(公共) */
    private String courseType;
    /** 所属班级组ID（班级课程用） */
    private String groupId;
    /** 来源课程ID（转公共时关联） */
    private String sourceCourseId;
    /** 状态 draft/pending/published/rejected */
    private String status;
    /** 审核意见 */
    private String auditRemark;
    /** 收藏数 */
    private Integer favoriteCount;
    /** 学习人数 */
    private Integer studyCount;

    /** 教师名称（非数据库字段） */
    @TableField(exist = false)
    private String teacherName;
    /** 组名称（非数据库字段） */
    @TableField(exist = false)
    private String groupName;

    /** 关联班级ID列表（非数据库字段） */
    @TableField(exist = false)
    private java.util.List<String> groupIds;
}
