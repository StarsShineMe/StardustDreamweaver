package com.stardust.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.stardust.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * MinIO 文件记录表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_file")
public class SysFile extends BaseEntity {

    /** 原始文件名 */
    private String fileName;
    /** MinIO 对象路径 */
    private String filePath;
    /** 文件大小（字节） */
    private Long fileSize;
    /** 文件类型 */
    private String fileType;
    /** 关联业务模块 */
    private String bizModule;
    /** 关联业务ID */
    private String bizId;
}
