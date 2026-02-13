package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 答题记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_answer_record")
public class LearnAnswerRecord extends BaseEntity {

    /** 考试记录ID */
    private String examRecordId;
    /** 题目ID */
    private String questionId;
    /** 学生答案 */
    private String studentAnswer;
    /** 是否正确 0否 1是 */
    private Integer isCorrect;
    /** 得分 */
    private Integer score;
    /** 教师评语（简答批改） */
    private String teacherComment;
    /** 是否已批改（简答题） 0否 1是 */
    private Integer isGraded;

    /** 题目详情（非数据库字段） */
    @TableField(exist = false)
    private LearnQuestion question;
}
