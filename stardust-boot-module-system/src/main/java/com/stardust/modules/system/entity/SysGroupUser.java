package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 组用户关联表
 */
@Data
@TableName("sys_group_user")
public class SysGroupUser implements Serializable {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;
    /** 组ID */
    private String groupId;
    /** 用户ID */
    private String userId;
    /** 角色类型 teacher/student */
    private String roleType;

    /** 用户名（非数据库字段） */
    @TableField(exist = false)
    private String username;
    /** 真实姓名（非数据库字段） */
    @TableField(exist = false)
    private String realname;
}
