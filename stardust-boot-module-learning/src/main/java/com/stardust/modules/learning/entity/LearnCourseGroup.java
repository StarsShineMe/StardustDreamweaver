package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 课程-班级关联表
 */
@Data
@TableName("learn_course_group")
public class LearnCourseGroup implements Serializable {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 课程ID */
    private String courseId;
    /** 班级ID */
    private String groupId;
}
