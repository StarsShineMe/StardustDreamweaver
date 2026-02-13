package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典项表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_item")
public class SysDictItem extends BaseEntity {

    /** 字典ID */
    private String dictId;
    /** 字典项文本 */
    private String itemText;
    /** 字典项值 */
    private String itemValue;
    /** 排序 */
    private Integer sortOrder;
    /** 状态 0正常 1禁用 */
    private Integer status;
}
