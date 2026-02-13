package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.common.constant.CommonConstant;
import com.stardust.modules.learning.entity.*;
import com.stardust.modules.learning.service.CourseService;
import com.stardust.modules.system.entity.SysGroupUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "课程管理")
@RestController
@RequestMapping("/learn/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final com.stardust.modules.system.service.SysGroupUserService groupUserService;

    @Operation(summary = "分页查询课程（管理员/全部）")
    @GetMapping("/list")
    public Result<IPage<LearnCourse>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String teacherId,
            @RequestParam(required = false) String courseType) {
        return Result.ok(courseService.pageList(pageNo, pageSize, keyword, status, teacherId, courseType));
    }

    @Operation(summary = "教师的课程列表")
    @GetMapping("/myCourses")
    public Result<IPage<LearnCourse>> myCourses(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String courseType,
            Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();
        return Result.ok(courseService.pageList(pageNo, pageSize, keyword, status, teacherId, courseType));
    }

    @Operation(summary = "获取班级课程")
    @GetMapping("/groupCourses/{groupId}")
    public Result<IPage<LearnCourse>> groupCourses(
            @PathVariable String groupId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(courseService.getGroupCourses(pageNo, pageSize, groupId, keyword));
    }

    @Operation(summary = "课程详情")
    @GetMapping("/{id}")
    public Result<LearnCourse> detail(@PathVariable String id) {
        return Result.ok(courseService.getCourseDetail(id));
    }

    @Operation(summary = "新增课程")
    @PostMapping("/add")
    public Result<?> add(@RequestBody LearnCourse course, Authentication authentication) {
        course.setTeacherId((String) authentication.getPrincipal());
        if (course.getCourseType() == null) course.setCourseType("group");
        course.setStatus(CommonConstant.COURSE_STATUS_DRAFT);
        course.setFavoriteCount(0);
        course.setStudyCount(0);
        courseService.saveCourse(course);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑课程")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody LearnCourse course) {
        courseService.saveCourse(course);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除课程")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        courseService.removeById(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "发布班级课程（无需审核）")
    @PutMapping("/publishGroup/{id}")
    public Result<?> publishGroupCourse(@PathVariable String id) {
        courseService.publishGroupCourse(id);
        return Result.ok("班级课程已发布");
    }

    @Operation(summary = "提交审核（公共课程）")
    @PutMapping("/submitAudit/{id}")
    public Result<?> submitAudit(@PathVariable String id) {
        courseService.submitAudit(id);
        return Result.ok("已提交审核");
    }

    @Operation(summary = "发布为公共课程（从班级课程转换）")
    @PostMapping("/publishToPublic/{id}")
    public Result<?> publishToPublic(@PathVariable String id) {
        courseService.publishToPublic(id);
        return Result.ok("已提交公共审核");
    }

    @Operation(summary = "审核课程（管理员，仅公共课程）")
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        String courseId = (String) params.get("courseId");
        boolean approved = Boolean.TRUE.equals(params.get("approved"));
        String remark = (String) params.get("remark");
        courseService.auditCourse(courseId, approved, remark);
        return Result.ok("审核完成");
    }

    @Operation(summary = "获取章节树")
    @GetMapping("/chapters/{courseId}")
    public Result<List<LearnChapter>> chapters(@PathVariable String courseId) {
        return Result.ok(courseService.getChapterTree(courseId));
    }

    @Operation(summary = "搜索已发布公共课程（学生用）")
    @GetMapping("/search")
    public Result<IPage<LearnCourse>> search(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.ok(courseService.searchPublished(pageNo, pageSize, keyword, category));
    }

    @Operation(summary = "收藏/取消收藏")
    @PostMapping("/favorite/{courseId}")
    public Result<Boolean> toggleFavorite(@PathVariable String courseId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        boolean isFav = courseService.toggleFavorite(userId, courseId);
        return Result.ok(isFav ? "已收藏" : "已取消收藏", isFav);
    }

    @Operation(summary = "我的收藏")
    @GetMapping("/favorites")
    public Result<List<LearnCourse>> favorites(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(courseService.getFavorites(userId));
    }

    @Operation(summary = "获取学生所在班级的课程")
    @GetMapping("/student/groupCourses")
    public Result<List<LearnCourse>> getStudentGroupCourses(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        // 获取用户所在的所有班级ID
        List<SysGroupUser> groupUsers = groupUserService.list(new LambdaQueryWrapper<SysGroupUser>().eq(SysGroupUser::getUserId, userId));
        List<String> groupIds = groupUsers.stream().map(SysGroupUser::getGroupId).toList();
        
        return Result.ok(courseService.getStudentGroupCourses(groupIds));
    }
}
