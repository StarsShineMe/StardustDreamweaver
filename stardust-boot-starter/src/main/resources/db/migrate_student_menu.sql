-- =============================================
-- 学生端菜单修复（补充缺失菜单和角色授权）
-- 运行前请确保数据库已存在
-- =============================================

-- 补充菜单记录（INSERT IGNORE 如果已存在则跳过）
INSERT IGNORE INTO sys_menu (id, parent_id, name, path, component, icon, sort_no, menu_type) VALUES
('menu-grade', 'menu-study', '成绩查询', '/study/grade', 'student/MyExamRecords', 'TrophyOutlined', 5, 1);

-- 补充学生角色授权（成绩查询）
INSERT IGNORE INTO sys_role_menu (id, role_id, menu_id) VALUES
('rm-s6', 'role-student', 'menu-grade');
