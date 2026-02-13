package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 题库分类表（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_question_category")
public class LearnQuestionCategory extends BaseEntity {

    /** 分类名称 */
    private String categoryName;
    /** 父分类ID（"0"为根节点） */
    private String parentId;
    /** 教师ID */
    private String teacherId;
    /** 排序号 */
    private Integer sortNo;

    /** 子分类 */
    @TableField(exist = false)
    private List<LearnQuestionCategory> children;
    /** 题目数量（非数据库字段） */
    @TableField(exist = false)
    private Integer questionCount;
}
