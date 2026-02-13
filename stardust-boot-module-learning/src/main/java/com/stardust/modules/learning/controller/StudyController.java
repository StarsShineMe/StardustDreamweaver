package com.stardust.modules.learning.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.LearnStudyRecord;
import com.stardust.modules.learning.service.StudyRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "学习记录")
@RestController
@RequestMapping("/learn/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyRecordService studyRecordService;

    @Operation(summary = "更新学习进度")
    @PostMapping("/progress")
    public Result<?> updateProgress(@RequestBody Map<String, Object> params, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        String courseId = (String) params.get("courseId");
        String resourceId = (String) params.get("resourceId");
        int progress = ((Number) params.get("progress")).intValue();
        int duration = ((Number) params.get("duration")).intValue();
        studyRecordService.updateProgress(userId, courseId, resourceId, progress, duration);
        return Result.ok("更新成功");
    }

    @Operation(summary = "视频心跳")
    @PostMapping("/heartbeat")
    public Result<?> heartbeat(@RequestBody Map<String, Object> params, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        String courseId = (String) params.get("courseId");
        String resourceId = (String) params.get("resourceId");
        int currentPosition = ((Number) params.get("currentPosition")).intValue();
        int durationInc = ((Number) params.get("durationInc")).intValue(); // 增量时长
        int totalDuration = ((Number) params.get("totalDuration")).intValue();
        studyRecordService.recordHeartbeat(userId, courseId, resourceId, currentPosition, durationInc, totalDuration);
        return Result.ok();
    }

    @Operation(summary = "获取单条学习记录")
    @GetMapping("/record")
    public Result<LearnStudyRecord> getRecord(@RequestParam String resourceId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(studyRecordService.getRecord(userId, resourceId));
    }

    @Operation(summary = "我的学习记录")
    @GetMapping("/records")
    public Result<List<LearnStudyRecord>> myRecords(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(studyRecordService.getStudyRecords(userId));
    }

    @Operation(summary = "课程学习进度")
    @GetMapping("/courseProgress/{courseId}")
    public Result<Map<String, Object>> courseProgress(@PathVariable String courseId, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(studyRecordService.getCourseProgress(userId, courseId));
    }

    @Operation(summary = "平台学习统计（管理员）")
    @GetMapping("/platformStats")
    public Result<Map<String, Object>> platformStats() {
        return Result.ok(studyRecordService.getPlatformStats());
    }

    @Operation(summary = "班级学习统计")
    @GetMapping("/groupStats")
    public Result<List<Map<String, Object>>> groupStats(@RequestParam String courseId, @RequestParam String groupId) {
        return Result.ok(studyRecordService.getGroupStats(courseId, groupId));
    }
}
