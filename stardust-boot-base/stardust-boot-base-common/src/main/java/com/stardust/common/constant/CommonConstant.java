package com.stardust.common.constant;

/**
 * 公共常量
 */
public interface CommonConstant {

    /** 正常状态 */
    Integer STATUS_NORMAL = 0;
    /** 禁用状态 */
    Integer STATUS_DISABLE = 1;

    /** 删除标记：未删除 */
    Integer DEL_FLAG_0 = 0;
    /** 删除标记：已删除 */
    Integer DEL_FLAG_1 = 1;

    /** 角色：管理员 */
    String ROLE_ADMIN = "admin";
    /** 角色：教师 */
    String ROLE_TEACHER = "teacher";
    /** 角色：学生 */
    String ROLE_STUDENT = "student";

    /** 菜单类型：目录 */
    Integer MENU_TYPE_DIR = 0;
    /** 菜单类型：菜单 */
    Integer MENU_TYPE_MENU = 1;
    /** 菜单类型：按钮/权限 */
    Integer MENU_TYPE_BUTTON = 2;

    /** 课程状态 */
    String COURSE_STATUS_DRAFT = "draft";
    String COURSE_STATUS_PENDING = "pending";
    String COURSE_STATUS_PUBLISHED = "published";
    String COURSE_STATUS_REJECTED = "rejected";

    /** 考试类型 */
    String EXAM_TYPE_EXAM = "exam";
    String EXAM_TYPE_EXERCISE = "exercise";

    /** 题目类型 */
    String QUESTION_TYPE_SINGLE = "single";
    String QUESTION_TYPE_MULTI = "multi";
    String QUESTION_TYPE_FILL = "fill";
    String QUESTION_TYPE_JUDGE = "judge";
    String QUESTION_TYPE_ESSAY = "essay";
}
