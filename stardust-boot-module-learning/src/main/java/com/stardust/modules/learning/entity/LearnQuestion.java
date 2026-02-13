package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 题目表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_question")
public class LearnQuestion extends BaseEntity {

    /** 所属分类ID */
    private String categoryId;
    /** 题目类型 single/multi/fill/essay */
    private String questionType;
    /** 题干 */
    private String questionContent;
    /** 选项JSON [{"label":"A","value":"选项内容"},…] */
    private String options;
    /** 正确答案（单选A / 多选A,B / 填空答案 / 简答参考答案） */
    private String answer;
    /** 答案解析 */
    private String analysis;
    /** 分值 */
    private Integer score;
    /** 难度 1简单 2中等 3困难 */
    private Integer difficulty;
    /** 教师ID */
    private String teacherId;
}
