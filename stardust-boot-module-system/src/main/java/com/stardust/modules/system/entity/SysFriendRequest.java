package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_friend_request")
public class SysFriendRequest {

    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    private String fromUserId;
    private String toUserId;
    /** 0待处理 1同意 2拒绝 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
