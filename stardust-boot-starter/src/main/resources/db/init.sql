-- =====================================================
-- 星尘织梦学习平台 - 数据库初始化脚本
-- Database: MySQL 8.0+
-- =====================================================
CREATE DATABASE IF NOT EXISTS stardust_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE stardust_db;

-- =====================================================
-- 系统管理模块
-- =====================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    realname VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(500) COMMENT '头像路径',
    status INT DEFAULT 0 COMMENT '状态 0正常 1禁用',
    role_code VARCHAR(20) COMMENT '角色编码 admin/teacher/student',
    create_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by VARCHAR(50) COMMENT '更新人',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    del_flag INT DEFAULT 0 COMMENT '删除标记 0未删除 1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    role_id VARCHAR(36) NOT NULL COMMENT '角色ID',
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 菜单/权限表
CREATE TABLE IF NOT EXISTS sys_menu (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    parent_id VARCHAR(36) DEFAULT '0' COMMENT '父菜单ID',
    name VARCHAR(100) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '前端组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    menu_type INT DEFAULT 0 COMMENT '类型 0目录 1菜单 2按钮',
    perms VARCHAR(200) COMMENT '权限标识',
    hidden INT DEFAULT 0 COMMENT '是否隐藏 0否 1是',
    redirect VARCHAR(200) COMMENT '重定向地址',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    role_id VARCHAR(36) NOT NULL COMMENT '角色ID',
    menu_id VARCHAR(36) NOT NULL COMMENT '菜单ID',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 组表
CREATE TABLE IF NOT EXISTS sys_group (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    group_name VARCHAR(100) NOT NULL COMMENT '组名称',
    description VARCHAR(500) COMMENT '描述',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组表';

-- 组用户关联表
CREATE TABLE IF NOT EXISTS sys_group_user (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    group_id VARCHAR(36) NOT NULL COMMENT '组ID',
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    role_type VARCHAR(20) NOT NULL COMMENT '角色类型 teacher/student',
    INDEX idx_group_id (group_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组用户关联表';

-- 通知公告表
CREATE TABLE IF NOT EXISTS sys_notice (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    notice_type INT DEFAULT 1 COMMENT '类型 1通知 2公告',
    status INT DEFAULT 0 COMMENT '状态 0草稿 1已发布',
    publisher_id VARCHAR(36) COMMENT '发布者ID',
    target_roles VARCHAR(200) DEFAULT 'all' COMMENT '目标角色',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- 字典表
CREATE TABLE IF NOT EXISTS sys_dict (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_code VARCHAR(100) NOT NULL UNIQUE COMMENT '字典编码',
    description VARCHAR(200) COMMENT '描述',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典表';

-- 字典项表
CREATE TABLE IF NOT EXISTS sys_dict_item (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    dict_id VARCHAR(36) NOT NULL COMMENT '字典ID',
    item_text VARCHAR(200) NOT NULL COMMENT '字典项文本',
    item_value VARCHAR(200) NOT NULL COMMENT '字典项值',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 0 COMMENT '状态 0正常 1禁用',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_dict_id (dict_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典项表';

-- 文件记录表
CREATE TABLE IF NOT EXISTS sys_file (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    file_name VARCHAR(500) COMMENT '原始文件名',
    file_path VARCHAR(500) COMMENT 'MinIO对象路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(100) COMMENT '文件类型',
    biz_module VARCHAR(100) COMMENT '关联业务模块',
    biz_id VARCHAR(36) COMMENT '关联业务ID',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件记录表';

-- =====================================================
-- 学习模块
-- =====================================================

-- 课程表
CREATE TABLE IF NOT EXISTS learn_course (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_name VARCHAR(200) NOT NULL COMMENT '课程名称',
    description TEXT COMMENT '课程描述',
    cover_image VARCHAR(500) COMMENT '封面图',
    teacher_id VARCHAR(36) COMMENT '教师ID',
    category VARCHAR(100) COMMENT '分类',
    course_type VARCHAR(20) DEFAULT 'group' COMMENT '类型 group(班级课程)/public(公共课程)',
    group_id VARCHAR(36) COMMENT '所属班级组ID(班级课程)',
    source_course_id VARCHAR(36) COMMENT '来源课程ID(转公共时关联)',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态 draft/pending/published/rejected',
    audit_remark VARCHAR(500) COMMENT '审核意见',
    favorite_count INT DEFAULT 0 COMMENT '收藏数',
    study_count INT DEFAULT 0 COMMENT '学习人数',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_status (status),
    INDEX idx_course_type (course_type),
    INDEX idx_group_id (group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 章节表
CREATE TABLE IF NOT EXISTS learn_chapter (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '课程ID',
    parent_id VARCHAR(36) DEFAULT '0' COMMENT '父章节ID',
    chapter_name VARCHAR(200) NOT NULL COMMENT '章节名称',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节表';

-- 资源表
CREATE TABLE IF NOT EXISTS learn_resource (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    chapter_id VARCHAR(36) NOT NULL COMMENT '章节ID',
    resource_type VARCHAR(20) COMMENT '类型 video/article/quiz',
    resource_name VARCHAR(200) COMMENT '资源名称',
    file_path VARCHAR(500) COMMENT 'MinIO文件路径(video用)',
    file_size BIGINT COMMENT '文件大小',
    duration INT COMMENT '视频时长(秒)',
    content LONGTEXT COMMENT '富文本内容(article用)',
    exam_id VARCHAR(36) COMMENT '关联考试ID(quiz用)',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_chapter_id (chapter_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资源表';

-- 课程收藏表
CREATE TABLE IF NOT EXISTS learn_course_favorite (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    course_id VARCHAR(36) NOT NULL COMMENT '课程ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_course (user_id, course_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程收藏表';

-- 学习记录表
CREATE TABLE IF NOT EXISTS learn_study_record (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    course_id VARCHAR(36) COMMENT '课程ID',
    resource_id VARCHAR(36) COMMENT '资源ID',
    progress INT DEFAULT 0 COMMENT '学习进度 0-100',
    study_duration INT DEFAULT 0 COMMENT '学习时长(秒)',
    last_study_time DATETIME COMMENT '最后学习时间',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_user_id (user_id),
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习记录表';

-- 题库分类表
CREATE TABLE IF NOT EXISTS learn_question_category (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id VARCHAR(36) DEFAULT '0' COMMENT '父分类ID',
    teacher_id VARCHAR(36) COMMENT '教师ID',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_teacher_id (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库分类表';

-- 题目表
CREATE TABLE IF NOT EXISTS learn_question (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    category_id VARCHAR(36) COMMENT '所属分类ID',
    question_type VARCHAR(20) NOT NULL COMMENT '类型 single/multi/fill/essay',
    question_content TEXT NOT NULL COMMENT '题干',
    options TEXT COMMENT '选项JSON',
    answer TEXT COMMENT '正确答案',
    analysis TEXT COMMENT '答案解析',
    score INT DEFAULT 5 COMMENT '分值',
    difficulty INT DEFAULT 1 COMMENT '难度 1简单 2中等 3困难',
    teacher_id VARCHAR(36) COMMENT '教师ID',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_category_id (category_id),
    INDEX idx_question_type (question_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题目表';

-- 考试/练习表
CREATE TABLE IF NOT EXISTS learn_exam (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    exam_name VARCHAR(200) NOT NULL COMMENT '考试名称',
    exam_type VARCHAR(20) DEFAULT 'exam' COMMENT '类型 exam/exercise/homework',
    course_id VARCHAR(36) COMMENT '关联课程ID',
    group_id VARCHAR(36) COMMENT '发布到的组ID',
    teacher_id VARCHAR(36) COMMENT '教师ID',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    duration INT COMMENT '考试时长(分钟)',
    total_score INT DEFAULT 100 COMMENT '总分',
    score_mode VARCHAR(20) DEFAULT 'per_question' COMMENT '分数模式 per_type(按题型)/per_question(按题)',
    extract_mode VARCHAR(20) DEFAULT 'manual' COMMENT '抽题模式 manual(手动)/random(随机)',
    extract_config TEXT COMMENT '随机抽题配置JSON [{categoryId,questionType,count,score}]',
    status INT DEFAULT 0 COMMENT '状态 0草稿 1已发布 2已结束',
    description TEXT COMMENT '描述',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_teacher_id (teacher_id),
    INDEX idx_group_id (group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试练习表';

-- 考试题目关联表
CREATE TABLE IF NOT EXISTS learn_exam_question (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    exam_id VARCHAR(36) NOT NULL COMMENT '考试ID',
    question_id VARCHAR(36) NOT NULL COMMENT '题目ID',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    score INT DEFAULT 5 COMMENT '该题分值',
    INDEX idx_exam_id (exam_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试题目关联表';

-- 考试记录表
CREATE TABLE IF NOT EXISTS learn_exam_record (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    exam_id VARCHAR(36) NOT NULL COMMENT '考试ID',
    student_id VARCHAR(36) NOT NULL COMMENT '学生ID',
    start_time DATETIME COMMENT '开始时间',
    submit_time DATETIME COMMENT '提交时间',
    total_score INT DEFAULT 0 COMMENT '总得分',
    status INT DEFAULT 0 COMMENT '状态 0答题中 1已提交 2已批改',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_exam_id (exam_id),
    INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- 答题记录表
CREATE TABLE IF NOT EXISTS learn_answer_record (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    exam_record_id VARCHAR(36) NOT NULL COMMENT '考试记录ID',
    question_id VARCHAR(36) NOT NULL COMMENT '题目ID',
    student_answer TEXT COMMENT '学生答案',
    is_correct INT DEFAULT 0 COMMENT '是否正确 0否 1是',
    score INT DEFAULT 0 COMMENT '得分',
    teacher_comment TEXT COMMENT '教师评语(简答批改)',
    is_graded INT DEFAULT 0 COMMENT '是否已批改 0否 1是',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_flag INT DEFAULT 0,
    INDEX idx_exam_record_id (exam_record_id),
    INDEX idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题记录表';

-- =====================================================
-- 初始数据
-- =====================================================

-- 默认角色
INSERT IGNORE INTO sys_role (id, role_name, role_code, description) VALUES
('role-admin', '管理员', 'admin', '系统管理员，拥有全部权限'),
('role-teacher', '教师', 'teacher', '教师角色，可管理课程和考试'),
('role-student', '学生', 'student', '学生角色，可浏览课程和参加考试');

-- 默认管理员 (密码: admin123, BCrypt加密)
INSERT IGNORE INTO sys_user (id, username, password, realname, role_code, status) VALUES
('user-admin', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'admin', 0);

-- 默认教师 (密码: 123456)
INSERT IGNORE INTO sys_user (id, username, password, realname, role_code, status) VALUES
('user-teacher', 'teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张老师', 'teacher', 0);

-- 默认学生 (密码: 123456)
INSERT IGNORE INTO sys_user (id, username, password, realname, role_code, status) VALUES
('user-student', 'student', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李同学', 'student', 0);

-- 用户角色关联
INSERT IGNORE INTO sys_user_role (id, user_id, role_id) VALUES
('ur-1', 'user-admin', 'role-admin'),
('ur-2', 'user-teacher', 'role-teacher'),
('ur-3', 'user-student', 'role-student');

-- 修复: 回填 role_code 为空的用户（从 user_role 关联表查询）
UPDATE sys_user u
JOIN sys_user_role ur ON u.id = ur.user_id
JOIN sys_role r ON ur.role_id = r.id
SET u.role_code = r.role_code
WHERE u.role_code IS NULL OR u.role_code = '';

-- =====================================================
-- 菜单初始数据（动态路由核心）
-- =====================================================

-- 一级目录 - 系统管理
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-sys', '0', '系统管理', '/system', 'layouts/RouteView', 'SettingOutlined', 1, 0);

INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type, perms) VALUES
('menu-user', 'menu-sys', '用户管理', '/system/user', 'system/UserList', 'UserOutlined', 1, 1, 'sys:user:list'),
('menu-role', 'menu-sys', '角色管理', '/system/role', 'system/RoleList', 'TeamOutlined', 2, 1, 'sys:role:list'),
('menu-menu', 'menu-sys', '菜单管理', '/system/menu', 'system/MenuList', 'MenuOutlined', 3, 1, 'sys:menu:list'),
('menu-group', 'menu-sys', '组管理', '/system/group', 'system/GroupList', 'ApartmentOutlined', 4, 1, 'sys:group:list'),
('menu-dict', 'menu-sys', '字典管理', '/system/dict', 'system/DictList', 'BookOutlined', 5, 1, 'sys:dict:list'),
('menu-notice', 'menu-sys', '通知公告', '/system/notice', 'system/NoticeList', 'BellOutlined', 6, 1, 'sys:notice:list'),
('menu-file', 'menu-sys', 'MinIO数据维护', '/system/file', 'system/FileManager', 'FolderOutlined', 7, 1, 'sys:file:list');

-- 一级目录 - 课程管理（管理员）
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-course-admin', '0', '课程管理', '/courseAdmin', 'layouts/RouteView', 'ReadOutlined', 2, 0);

INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type, perms) VALUES
('menu-audit', 'menu-course-admin', '课程审核', '/courseAdmin/audit', 'admin/CourseAudit', 'FormOutlined', 1, 1, 'course:audit');

-- 一级目录 - 平台监控
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-monitor', '0', '平台监控', '/monitor', 'layouts/RouteView', 'DashboardOutlined', 3, 0);

INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type, perms) VALUES
('menu-platform', 'menu-monitor', '数据监控', '/monitor/platform', 'admin/PlatformMonitor', 'BarChartOutlined', 1, 1, 'monitor:view'),
('menu-usage', 'menu-monitor', '使用分析', '/monitor/usage', 'admin/UsageAnalysis', 'LineChartOutlined', 2, 1, 'monitor:usage');

-- 教师端菜单
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-teach', '0', '教学管理', '/teach', 'layouts/RouteView', 'BookOutlined', 4, 0);

INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type, perms) VALUES
('menu-tcourse', 'menu-teach', '课程管理', '/teach/course', 'teacher/TeacherCourse', 'VideoCameraOutlined', 1, 1, 'teach:course'),
('menu-question', 'menu-teach', '题库管理', '/teach/question', 'teacher/QuestionBank', 'FileTextOutlined', 2, 1, 'teach:question'),
('menu-exam', 'menu-teach', '考试管理', '/teach/exam', 'teacher/ExamManage', 'FormOutlined', 3, 1, 'teach:exam'),
('menu-grading', 'menu-teach', '批改管理', '/teach/grading', 'teacher/ExamGrading', 'EditOutlined', 4, 1, 'teach:grading'),
('menu-stats', 'menu-teach', '答题统计', '/teach/statistics', 'teacher/AnswerStatistics', 'PieChartOutlined', 5, 1, 'teach:stats'),
('menu-tgroup', 'menu-teach', '我的组', '/teach/groups', 'teacher/MyGroups', 'TeamOutlined', 6, 1, 'teach:group');

-- 学生端菜单
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-study', '0', '学习中心', '/study', 'layouts/RouteView', 'ReadOutlined', 5, 0);

INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type, perms) VALUES
('menu-browse', 'menu-study', '课程浏览', '/study/browse', 'student/CourseBrowse', 'AppstoreOutlined', 1, 1, 'study:browse'),
('menu-favorite', 'menu-study', '我的收藏', '/study/favorite', 'student/MyFavorites', 'HeartOutlined', 2, 1, 'study:favorite'),
('menu-sexam', 'menu-study', '在线考试', '/study/exam', 'student/OnlineExam', 'FormOutlined', 3, 1, 'study:exam'),
('menu-record', 'menu-study', '学习记录', '/study/record', 'student/StudyRecords', 'HistoryOutlined', 4, 1, 'study:record'),
('menu-grade', 'menu-study', '成绩查询', '/study/grade', 'student/MyExamRecords', 'TrophyOutlined', 5, 1, 'study:grade');

-- =====================================================
-- 角色菜单授权
-- =====================================================

-- 管理员: 所有菜单
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
('rm-a1', 'role-admin', 'menu-sys'),
('rm-a2', 'role-admin', 'menu-user'),
('rm-a3', 'role-admin', 'menu-role'),
('rm-a4', 'role-admin', 'menu-menu'),
('rm-a5', 'role-admin', 'menu-group'),
('rm-a6', 'role-admin', 'menu-dict'),
('rm-a7', 'role-admin', 'menu-notice'),
('rm-a8', 'role-admin', 'menu-file'),
('rm-a9', 'role-admin', 'menu-course-admin'),
('rm-a10', 'role-admin', 'menu-audit'),
('rm-a11', 'role-admin', 'menu-monitor'),
('rm-a12', 'role-admin', 'menu-platform'),
('rm-a13', 'role-admin', 'menu-usage');

-- 教师: 教学管理
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
('rm-t1', 'role-teacher', 'menu-teach'),
('rm-t2', 'role-teacher', 'menu-tcourse'),
('rm-t3', 'role-teacher', 'menu-question'),
('rm-t4', 'role-teacher', 'menu-exam'),
('rm-t5', 'role-teacher', 'menu-grading'),
('rm-t6', 'role-teacher', 'menu-stats'),
('rm-t7', 'role-teacher', 'menu-tgroup');

-- 学生: 学习中心
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
('rm-s1', 'role-student', 'menu-study'),
('rm-s2', 'role-student', 'menu-browse'),
('rm-s3', 'role-student', 'menu-favorite'),
('rm-s4', 'role-student', 'menu-sexam'),
('rm-s5', 'role-student', 'menu-record'),
('rm-s6', 'role-student', 'menu-grade');

-- 字典初始数据
INSERT IGNORE INTO sys_dict (id, dict_name, dict_code, description) VALUES
('dict-1', '课程分类', 'course_category', '课程分类字典'),
('dict-2', '题目类型', 'question_type', '题目类型字典');

INSERT IGNORE INTO sys_dict_item (id, dict_id, item_text, item_value, sort_order) VALUES
('di-1', 'dict-1', '编程开发', 'programming', 1),
('di-2', 'dict-1', '数据科学', 'data_science', 2),
('di-3', 'dict-1', '人工智能', 'ai', 3),
('di-4', 'dict-1', '设计美术', 'design', 4),
('di-5', 'dict-1', '语言学习', 'language', 5),
('di-6', 'dict-2', '单选题', 'single', 1),
('di-7', 'dict-2', '多选题', 'multi', 2),
('di-8', 'dict-2', '填空题', 'fill', 3),
('di-9', 'dict-2', '简答题', 'essay', 4);

-- =====================================================
-- 数据库迁移 - 安全添加新列（已有列则跳过）
-- =====================================================
-- 课程-班级关联表 (多对多)
CREATE TABLE IF NOT EXISTS learn_course_group (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '课程ID',
    group_id VARCHAR(36) NOT NULL COMMENT '班级ID',
    INDEX idx_course_id (course_id),
    INDEX idx_group_id (group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程班级关联表';

-- 章节表 (树形结构)
CREATE TABLE IF NOT EXISTS learn_chapter (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    course_id VARCHAR(36) NOT NULL COMMENT '课程ID',
    parent_id VARCHAR(36) DEFAULT '0' COMMENT '父章节ID',
    chapter_name VARCHAR(100) NOT NULL COMMENT '章节名称',
    sort_no INT DEFAULT 0 COMMENT '排序号',
    create_by VARCHAR(50),
    create_time DATETIME,
    update_by VARCHAR(50),
    update_time DATETIME,
    del_flag INT DEFAULT 0,
    INDEX idx_course_id (course_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程章节表';

DELIMITER //
CREATE PROCEDURE IF NOT EXISTS stardust_migrate()
BEGIN
    -- learn_course 新列
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_course' AND COLUMN_NAME = 'course_type') THEN
        ALTER TABLE learn_course ADD COLUMN course_type VARCHAR(20) DEFAULT 'group' COMMENT '课程类型 group/public' AFTER description;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_course' AND COLUMN_NAME = 'group_id') THEN
        ALTER TABLE learn_course ADD COLUMN group_id VARCHAR(36) COMMENT '班级ID' AFTER course_type;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_course' AND COLUMN_NAME = 'source_course_id') THEN
        ALTER TABLE learn_course ADD COLUMN source_course_id VARCHAR(36) COMMENT '来源课程ID（转公共时记录）' AFTER group_id;
    END IF;

    -- learn_resource 新列
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_resource' AND COLUMN_NAME = 'content') THEN
        ALTER TABLE learn_resource ADD COLUMN content TEXT COMMENT '图文内容(article类型)' AFTER file_size;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_resource' AND COLUMN_NAME = 'exam_id') THEN
        ALTER TABLE learn_resource ADD COLUMN exam_id VARCHAR(36) COMMENT '关联考试ID(quiz类型)' AFTER content;
    END IF;

    -- learn_exam 新列
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_exam' AND COLUMN_NAME = 'score_mode') THEN
        ALTER TABLE learn_exam ADD COLUMN score_mode VARCHAR(20) DEFAULT 'per_question' COMMENT '分数模式 per_question/per_type' AFTER description;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_exam' AND COLUMN_NAME = 'extract_mode') THEN
        ALTER TABLE learn_exam ADD COLUMN extract_mode VARCHAR(20) DEFAULT 'manual' COMMENT '抽题模式 manual/random' AFTER score_mode;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_exam' AND COLUMN_NAME = 'extract_config') THEN
        ALTER TABLE learn_exam ADD COLUMN extract_config TEXT COMMENT '抽题配置JSON' AFTER extract_mode;
    END IF;

    -- learn_study_record 新列
    IF NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'learn_study_record' AND COLUMN_NAME = 'max_watched_position') THEN
        ALTER TABLE learn_study_record ADD COLUMN max_watched_position INT DEFAULT 0 COMMENT '最大观看进度(秒)' AFTER study_duration;
    END IF;
END //
DELIMITER ;

CALL stardust_migrate();
DROP PROCEDURE IF EXISTS stardust_migrate;

ALTER TABLE learn_chapter
    ADD COLUMN `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签（根节点用，多标签可以逗号分隔或JSON）',
    ADD COLUMN `is_public` TINYINT(1) DEFAULT 0 COMMENT '是否为公共节点（0否，1是）仅根节点有效';


ALTER TABLE learn_question_category RENAME TO learn_question_chapter;
ALTER TABLE learn_question_chapter ADD COLUMN tag VARCHAR(100) COMMENT '标签';
ALTER TABLE learn_question CHANGE COLUMN category_id chapter_id VARCHAR(32) COMMENT '所属章节ID';
CREATE TABLE IF NOT EXISTS `learn_question_chapter` (
                                                        `id`           varchar(36)  NOT NULL,
                                                        `chapter_name` varchar(100) NOT NULL COMMENT '章节名称',
                                                        `parent_id`    varchar(36)  NOT NULL DEFAULT '0' COMMENT '父节点ID',
                                                        `tag`          varchar(255)          DEFAULT NULL COMMENT '标签，逗号分隔',
                                                        `sort_no`      int                   DEFAULT 0,
                                                        `create_by`    varchar(50)           DEFAULT NULL,
                                                        `create_time`  datetime              DEFAULT NULL,
                                                        `update_by`    varchar(50)           DEFAULT NULL,
                                                        `update_time`  datetime              DEFAULT NULL,
                                                        `del_flag`     int                   DEFAULT 0,
                                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库章节表';

-- learn_question 表新增字段（如字段不存在）
ALTER TABLE `learn_question`
    ADD COLUMN IF NOT EXISTS `chapter_id` varchar(36) DEFAULT NULL COMMENT '所属章节ID',
    ADD COLUMN IF NOT EXISTS `tag`        varchar(255) DEFAULT NULL COMMENT '标签';









CREATE TABLE IF NOT EXISTS `learn_question_chapter` (
                                                        `id`           varchar(36)  NOT NULL,
                                                        `chapter_name` varchar(100) NOT NULL COMMENT '章节名称',
                                                        `parent_id`    varchar(36)  NOT NULL DEFAULT '0' COMMENT '父节点ID',
                                                        `tag`          varchar(255)          DEFAULT NULL COMMENT '标签，逗号分隔',
                                                        `sort_no`      int                   DEFAULT 0,
                                                        `create_by`    varchar(50)           DEFAULT NULL,
                                                        `create_time`  datetime              DEFAULT NULL,
                                                        `update_by`    varchar(50)           DEFAULT NULL,
                                                        `update_time`  datetime              DEFAULT NULL,
                                                        `del_flag`     int                   DEFAULT 0,
                                                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库章节表';

-- learn_question 表新增字段（如字段不存在）
ALTER TABLE `learn_question`
    ADD COLUMN IF NOT EXISTS `chapter_id` varchar(36) DEFAULT NULL COMMENT '所属章节ID',
    ADD COLUMN IF NOT EXISTS `tag`        varchar(255) DEFAULT NULL COMMENT '标签';
