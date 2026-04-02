-- =============================================
-- 公共课程和评论表
-- 运行前请确保数据库已存在
-- =============================================

-- 公共课程表（仅存审核通过的公共课程）
CREATE TABLE IF NOT EXISTS learn_public_course (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '关联的原始课程ID',
    course_name VARCHAR(200) NOT NULL COMMENT '课程名称',
    description TEXT COMMENT '课程描述',
    cover_image VARCHAR(500) COMMENT '封面图路径',
    teacher_id VARCHAR(36) NOT NULL COMMENT '教师ID',
    teacher_name VARCHAR(100) COMMENT '教师名称（冗余）',
    category VARCHAR(50) COMMENT '课程分类',
    favorite_count INT DEFAULT 0 COMMENT '收藏数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    study_count INT DEFAULT 0 COMMENT '学习人数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    rating_avg DECIMAL(3,2) DEFAULT 0 COMMENT '平均评分',
    rating_count INT DEFAULT 0 COMMENT '评分次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_id (course_id),
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_category (category),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公共课程表（审核通过后存储）';

-- 评论表（支持嵌套回复）
CREATE TABLE IF NOT EXISTS learn_comment (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '课程ID',
    user_id VARCHAR(36) NOT NULL COMMENT '评论用户ID',
    user_name VARCHAR(100) COMMENT '用户名（冗余）',
    user_role VARCHAR(20) COMMENT '用户角色冗余',
    content TEXT NOT NULL COMMENT '评论内容',
    parent_id VARCHAR(36) COMMENT '父评论ID（null=顶级评论）',
    root_id VARCHAR(36) COMMENT '根评论ID（用于查询所有子回复）',
    reply_count INT DEFAULT 0 COMMENT '直接回复数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    is_deleted INT DEFAULT 0 COMMENT '是否删除 0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_id (course_id),
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_root_id (root_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程评论表（支持嵌套回复）';

-- 评分表（学生给公共课程打分）
CREATE TABLE IF NOT EXISTS learn_course_rating (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '公共课程ID',
    user_id VARCHAR(36) NOT NULL COMMENT '评分用户ID',
    score INT NOT NULL COMMENT '评分 1-5',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_course_user (course_id, user_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程评分表';
