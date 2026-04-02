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
 * 考试/练习/作业表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_exam")
public class LearnExam extends BaseEntity {

    /** 考试名称 */
    private String examName;
    /** 类型 exam/exercise/homework */
    private String examType;
    /** 关联课程ID */
    private String courseId;
    /** 发布到的组ID */
    private String groupId;
    /** 父考试ID（多班级发布时，子考试指向同一父考试；单班级或父考试本身为null） */
    private String parentExamId;
    /** 教师ID */
    private String teacherId;
    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    /** 考试时长（分钟） */
    private Integer duration;
    /** 总分 */
    private Integer totalScore;
    /** 分数模式 per_type(按题型统一)/per_question(按题独立) */
    private String scoreMode;
    /** 抽题模式 manual(手动选题)/random(随机抽取) */
    private String extractMode;
    /** 随机抽题配置JSON [{categoryId,questionType,count,score}] */
    private String extractConfig;
    /** 状态 0草稿 1已发布 2已结束 */
    private Integer status;
    /** 描述 */
    private String description;

    /** 考试题目列表 */
    @TableField(exist = false)
    private List<LearnExamQuestion> questions;
    /** 组名称 */
    @TableField(exist = false)
    private String groupName;
}
