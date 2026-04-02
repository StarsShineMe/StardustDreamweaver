package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_follow")
public class SysUserFollow {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String followerId;
    private String followeeId;
    private LocalDateTime createTime;
}
