package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 公共课程表（仅存储审核通过的公共课程）
 */
@Data
@TableName("learn_public_course")
public class LearnPublicCourse {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 关联的原始课程ID */
    private String courseId;

    /** 课程名称 */
    private String courseName;

    /** 课程描述 */
    private String description;

    /** 封面图路径 */
    private String coverImage;

    /** 教师ID */
    private String teacherId;

    /** 教师名称（冗余） */
    private String teacherName;

    /** 课程分类 */
    private String category;

    /** 收藏数 */
    private Integer favoriteCount = 0;

    /** 点赞数 */
    private Integer likeCount = 0;

    /** 学习人数 */
    private Integer studyCount = 0;

    /** 评论数 */
    private Integer commentCount = 0;

    /** 平均评分 */
    private BigDecimal ratingAvg = BigDecimal.ZERO;

    /** 评分次数 */
    private Integer ratingCount = 0;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
