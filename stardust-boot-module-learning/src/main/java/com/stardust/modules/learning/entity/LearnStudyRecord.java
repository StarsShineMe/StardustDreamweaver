package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 学习记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("learn_study_record")
public class LearnStudyRecord extends BaseEntity {

    /** 用户ID */
    private String userId;
    /** 课程ID */
    private String courseId;
    /** 资源ID */
    private String resourceId;
    /** 学习进度 0-100 */
    private Integer progress;
    /** 学习时长（秒） */
    private Integer studyDuration;
    /** 最大观看进度(秒) - 用于防快进 */
    private Integer maxWatchedPosition;
    /** 最后学习时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastStudyTime;
}
