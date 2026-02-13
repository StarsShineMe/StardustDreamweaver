package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 菜单/权限表（树形结构）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    /** 父ID（根节点为 "0"） */
    private String parentId;
    /** 菜单名称 */
    private String name;
    /** 菜单路径 */
    private String path;
    /** 前端组件路径 */
    private String component;
    /** 图标 */
    private String icon;
    /** 排序号 */
    private Integer sortNo;
    /** 菜单类型 0目录 1菜单 2按钮 */
    private Integer menuType;
    /** 权限标识 (如 sys:user:list) */
    private String perms;
    /** 是否隐藏 0否 1是 */
    private Integer hidden;
    /** 重定向地址 */
    private String redirect;

    /** 子菜单（非数据库字段） */
    @TableField(exist = false)
    private List<SysMenu> children;
}
