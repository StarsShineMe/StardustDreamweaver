package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试记录表（学生一次参加考试的记录）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_exam_record")
public class LearnExamRecord extends BaseEntity {

    /** 考试ID */
    private String examId;
    /** 学生ID */
    private String studentId;
    /** 开始答题时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitTime;
    /** 总得分 */
    private Integer totalScore;
    /** 状态 0答题中 1已提交 2已批改 */
    private Integer status;

    /** 答题记录列表 */
    @TableField(exist = false)
    private List<LearnAnswerRecord> answers;
    /** 学生姓名 */
    @TableField(exist = false)
    private String studentName;
    /** 考试名称 */
    @TableField(exist = false)
    private String examName;
    /** 考试类型 */
    @TableField(exist = false)
    private String examType;
}
