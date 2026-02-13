package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice")
public class SysNotice extends BaseEntity {

    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 类型 1通知 2公告 */
    private Integer noticeType;
    /** 状态 0草稿 1已发布 */
    private Integer status;
    /** 发布者ID */
    private String publisherId;
    /** 目标角色，逗号分隔（admin,teacher,student 或 all） */
    private String targetRoles;
}
