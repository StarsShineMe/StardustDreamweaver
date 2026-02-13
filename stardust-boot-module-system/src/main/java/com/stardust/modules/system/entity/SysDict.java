package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 字典表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {

    /** 字典名称 */
    private String dictName;
    /** 字典编码 */
    private String dictCode;
    /** 描述 */
    private String description;

    /** 字典项（非数据库字段） */
    @TableField(exist = false)
    private List<SysDictItem> dictItems;
}
