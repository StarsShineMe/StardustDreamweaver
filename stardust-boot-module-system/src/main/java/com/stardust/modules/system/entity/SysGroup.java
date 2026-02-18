package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 组表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_group")
public class SysGroup extends BaseEntity {

    /** 组名称 */
    private String groupName;
    /** 描述 */
    private String description;

    /** 组成员列表（非数据库字段） */
    @TableField(exist = false)
    private List<SysGroupUser> members;

    public List<SysGroupUser> getTeachers() {
        if (members == null) {
            return java.util.Collections.emptyList();
        }
        return members.stream()
                .filter(m -> "teacher".equals(m.getRoleType()))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<SysGroupUser> getStudents() {
        if (members == null) {
            return java.util.Collections.emptyList();
        }
        return members.stream()
                .filter(m -> "student".equals(m.getRoleType()))
                .collect(java.util.stream.Collectors.toList());
    }
}
