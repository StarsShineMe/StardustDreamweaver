package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_private_message")
public class SysPrivateMessage {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String fromUserId;
    private String toUserId;
    private String content;
    private Integer readFlag;
    private LocalDateTime createTime;
}
