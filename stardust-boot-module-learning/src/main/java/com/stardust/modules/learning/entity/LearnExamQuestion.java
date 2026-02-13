package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 考试题目关联表
 */
@Data
@TableName("learn_exam_question")
public class LearnExamQuestion implements Serializable {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 考试ID */
    private String examId;
    /** 题目ID */
    private String questionId;
    /** 排序号 */
    private Integer sortNo;
    /** 该题分值 */
    private Integer score;

    /** 题目详情（非数据库字段） */
    @TableField(exist = false)
    private LearnQuestion question;
}
