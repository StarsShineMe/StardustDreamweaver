package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("learn_public_course_like")
public class LearnPublicCourseLike {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String userId;
    /** 原始课程ID */
    private String courseId;
    private LocalDateTime createTime;
}
