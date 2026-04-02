-- 公共课程点赞
CREATE TABLE IF NOT EXISTS learn_public_course_like (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    course_id VARCHAR(36) NOT NULL COMMENT '原始课程ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_course (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公共课程点赞';

-- 已有库可执行：
-- ALTER TABLE learn_public_course ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数' AFTER favorite_count;

-- 关注（教师/用户）
CREATE TABLE IF NOT EXISTS sys_user_follow (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    follower_id VARCHAR(36) NOT NULL,
    followee_id VARCHAR(36) NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_follow (follower_id, followee_id),
    INDEX idx_followee (followee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户关注';

-- 好友申请
CREATE TABLE IF NOT EXISTS sys_friend_request (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    from_user_id VARCHAR(36) NOT NULL,
    to_user_id VARCHAR(36) NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待处理 1同意 2拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_to (to_user_id, status),
    INDEX idx_from (from_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友申请';

-- 私信
CREATE TABLE IF NOT EXISTS sys_private_message (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    from_user_id VARCHAR(36) NOT NULL,
    to_user_id VARCHAR(36) NOT NULL,
    content VARCHAR(2000) NOT NULL,
    read_flag TINYINT NOT NULL DEFAULT 0 COMMENT '0未读 1已读',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_to_time (to_user_id, create_time),
    INDEX idx_pair (from_user_id, to_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='私信';

-- 系统/站内通知
CREATE TABLE IF NOT EXISTS sys_user_notification (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content VARCHAR(2000),
    type VARCHAR(32) DEFAULT 'system' COMMENT 'system/friend/message',
    read_flag TINYINT NOT NULL DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_read (user_id, read_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户通知';
