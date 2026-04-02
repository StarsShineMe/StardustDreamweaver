package com.stardust.modules.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程评论表（支持嵌套回复）
 */
@Data
@TableName("learn_comment")
public class LearnComment {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /** 课程ID */
    private String courseId;

    /** 评论用户ID */
    private String userId;

    /** 用户名（冗余） */
    private String userName;

    /** 用户角色（冗余） */
    private String userRole;

    /** 评论内容 */
    private String content;

    /** 父评论ID（null=顶级评论） */
    private String parentId;

    /** 根评论ID（用于查询所有子回复） */
    private String rootId;

    /** 直接回复数 */
    private Integer replyCount = 0;

    /** 点赞数 */
    private Integer likeCount = 0;

    /** 是否删除 0否 1是 */
    private Integer isDeleted = 0;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 子回复列表（非数据库字段） */
    @TableField(exist = false)
    private List<LearnComment> children;

    /** 评论用户头像（非数据库字段） */
    @TableField(exist = false)
    private String avatar;
}
