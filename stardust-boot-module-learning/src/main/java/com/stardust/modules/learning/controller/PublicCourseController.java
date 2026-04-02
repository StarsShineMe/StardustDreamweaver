package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.LearnPublicCourse;
import com.stardust.modules.learning.service.PublicCourseService;
import com.stardust.modules.system.service.SocialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "公共课程管理")
@RestController
@RequestMapping("/learn/publicCourse")
@RequiredArgsConstructor
public class PublicCourseController {

    private final PublicCourseService publicCourseService;
    private final SocialService socialService;

    @Operation(summary = "公共课程分页列表")
    @GetMapping("/list")
    public Result<IPage<LearnPublicCourse>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "12") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        return Result.ok(publicCourseService.pageList(pageNo, pageSize, keyword, category));
    }

    @Operation(summary = "公共课程详情（通过原始课程ID）")
    @GetMapping("/detail/{courseId}")
    public Result<LearnPublicCourse> detail(@PathVariable String courseId) {
        LearnPublicCourse pub = publicCourseService.getByCourseId(courseId);
        return Result.ok(pub);
    }

    @Operation(summary = "公共课程互动状态（点赞/收藏/关注讲师）")
    @GetMapping("/interaction/{courseId}")
    public Result<Map<String, Object>> interaction(@PathVariable String courseId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        LearnPublicCourse pub = publicCourseService.getByCourseId(courseId);
        if (pub == null) {
            return Result.ok(new HashMap<>());
        }
        boolean following = StringUtils.hasText(pub.getTeacherId())
                && socialService.isFollowing(userId, pub.getTeacherId());
        return Result.ok(publicCourseService.buildInteractionState(userId, courseId, following));
    }

    @Operation(summary = "公共课程点赞/取消")
    @PostMapping("/like/{courseId}")
    public Result<Boolean> toggleLike(@PathVariable String courseId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(publicCourseService.toggleLike(userId, courseId));
    }
}
