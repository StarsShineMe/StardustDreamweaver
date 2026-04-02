package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.*;
import com.stardust.modules.learning.service.ExamService;
import com.stardust.modules.system.entity.SysGroupUser;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.service.SysGroupService;
import com.stardust.modules.system.service.SysGroupUserService;
import com.stardust.modules.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "考试/练习管理")
@RestController
@RequestMapping("/learn/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final SysGroupUserService groupUserService;
    private final SysGroupService groupService;
    private final SysUserService userService;

    @Operation(summary = "创建考试/练习（手动选题，支持多班级）")
    @PostMapping("/create")
    public Result<?> create(@RequestBody Map<String, Object> params, Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();

        @SuppressWarnings("unchecked")
        List<String> groupIds = (List<String>) params.get("groupIds");
        if (groupIds == null || groupIds.isEmpty()) {
            return Result.error("请至少选择一个发布班级");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> qList = (List<Map<String, Object>>) params.get("questions");
        List<LearnExamQuestion> questions = new java.util.ArrayList<>();
        if (qList != null) {
            for (Map<String, Object> q : qList) {
                LearnExamQuestion eq = new LearnExamQuestion();
                eq.setQuestionId((String) q.get("questionId"));
                eq.setScore(q.get("score") != null ? ((Number) q.get("score")).intValue() : 0);
                questions.add(eq);
            }
        }

        String examName = (String) params.get("examName");
        String examType = (String) params.get("examType");
        Integer duration = params.get("duration") != null ? ((Number) params.get("duration")).intValue() : null;
        Integer totalScore = params.get("totalScore") != null ? ((Number) params.get("totalScore")).intValue() : 100;
        String scoreMode = (String) params.getOrDefault("scoreMode", "per_question");
        String description = (String) params.get("description");
        String courseId = (String) params.get("courseId");

        // groupIds 只有一个时，走原有逻辑，不创建父考试
        if (groupIds.size() == 1) {
            LearnExam exam = new LearnExam();
            exam.setExamName(examName);
            exam.setExamType(examType);
            exam.setCourseId(courseId);
            exam.setGroupId(groupIds.get(0));
            exam.setTeacherId(teacherId);
            exam.setDuration(duration);
            exam.setTotalScore(totalScore);
            exam.setScoreMode(scoreMode);
            exam.setExtractMode("manual");
            exam.setStatus(0);
            exam.setDescription(description);
            examService.createExam(exam, questions);
            return Result.ok("创建成功");
        }

        // 多个班级：先创建父考试（无 groupId），再为每个班级创建子考试
        LearnExam parent = new LearnExam();
        parent.setExamName(examName);
        parent.setExamType(examType);
        parent.setCourseId(courseId);
        parent.setGroupId(null);
        parent.setTeacherId(teacherId);
        parent.setDuration(duration);
        parent.setTotalScore(totalScore);
        parent.setScoreMode(scoreMode);
        parent.setExtractMode("manual");
        parent.setStatus(0);
        parent.setDescription(description);
        parent.setParentExamId(null);
        examService.createExam(parent, new java.util.ArrayList<>()); // 父考试本身不关联题目

        for (String groupId : groupIds) {
            LearnExam child = new LearnExam();
            child.setExamName(examName);
            child.setExamType(examType);
            child.setCourseId(courseId);
            child.setGroupId(groupId);
            child.setTeacherId(teacherId);
            child.setDuration(duration);
            child.setTotalScore(totalScore);
            child.setScoreMode(scoreMode);
            child.setExtractMode("manual");
            child.setStatus(0);
            child.setDescription(description);
            child.setParentExamId(parent.getId());
            examService.createExam(child, questions);
        }

        return Result.ok("创建成功，已发布到 " + groupIds.size() + " 个班级");
    }

    @Operation(summary = "创建考试（随机抽题，支持多班级）")
    @PostMapping("/createRandom")
    public Result<?> createRandom(@RequestBody Map<String, Object> params, Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();

        @SuppressWarnings("unchecked")
        List<String> groupIds = (List<String>) params.get("groupIds");
        if (groupIds == null || groupIds.isEmpty()) {
            return Result.error("请至少选择一个发布班级");
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> extractRules = (List<Map<String, Object>>) params.get("extractRules");
        String extractConfig = new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(extractRules).toString();

        String examName = (String) params.get("examName");
        String examType = (String) params.get("examType");
        Integer duration = params.get("duration") != null ? ((Number) params.get("duration")).intValue() : null;
        String scoreMode = (String) params.getOrDefault("scoreMode", "per_question");
        String description = (String) params.get("description");
        String courseId = (String) params.get("courseId");

        if (groupIds.size() == 1) {
            LearnExam exam = new LearnExam();
            exam.setExamName(examName);
            exam.setExamType(examType);
            exam.setCourseId(courseId);
            exam.setGroupId(groupIds.get(0));
            exam.setTeacherId(teacherId);
            exam.setDuration(duration);
            exam.setScoreMode(scoreMode);
            exam.setStatus(0);
            exam.setDescription(description);
            exam.setExtractConfig(extractConfig);
            examService.createExamWithRandomExtract(exam, extractRules);
            return Result.ok("随机组卷成功");
        }

        LearnExam parent = new LearnExam();
        parent.setExamName(examName);
        parent.setExamType(examType);
        parent.setCourseId(courseId);
        parent.setGroupId(null);
        parent.setTeacherId(teacherId);
        parent.setDuration(duration);
        parent.setScoreMode(scoreMode);
        parent.setStatus(0);
        parent.setDescription(description);
        parent.setParentExamId(null);
        parent.setExtractConfig(extractConfig);
        examService.createExam(parent, new java.util.ArrayList<>());

        for (String groupId : groupIds) {
            LearnExam child = new LearnExam();
            child.setExamName(examName);
            child.setExamType(examType);
            child.setCourseId(courseId);
            child.setGroupId(groupId);
            child.setTeacherId(teacherId);
            child.setDuration(duration);
            child.setScoreMode(scoreMode);
            child.setStatus(0);
            child.setDescription(description);
            child.setParentExamId(parent.getId());
            child.setExtractConfig(extractConfig);
            examService.createExamWithRandomExtract(child, extractRules);
        }

        return Result.ok("随机组卷成功，已发布到 " + groupIds.size() + " 个班级");
    }

    @Operation(summary = "按题型设置分数")
    @PostMapping("/setScoreByType/{examId}")
    public Result<?> setScoreByType(@PathVariable String examId, @RequestBody Map<String, Integer> typeScoreMap) {
        examService.setScoreByType(examId, typeScoreMap);
        return Result.ok("分数设置成功");
    }

    @Operation(summary = "教师的考试列表")
    @GetMapping("/myExams")
    public Result<IPage<LearnExam>> myExams(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String examType,
            Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();
        return Result.ok(examService.pageByTeacher(pageNo, pageSize, teacherId, examType));
    }

    @Operation(summary = "考试详情（含题目）")
    @GetMapping("/{id}")
    public Result<LearnExam> detail(@PathVariable String id) {
        return Result.ok(examService.getExamDetail(id));
    }

    @Operation(summary = "发布考试")
    @PutMapping("/publish/{id}")
    public Result<?> publish(@PathVariable String id) {
        LearnExam exam = examService.getById(id);
        if (exam != null) {
            exam.setStatus(1);
            examService.updateById(exam);
        }
        return Result.ok("已发布");
    }

    @Operation(summary = "删除考试")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        examService.removeById(id);
        return Result.ok("删除成功");
    }

    // === 学生答题 ===

    @Operation(summary = "学生开始答题")
    @PostMapping("/start/{examId}")
    public Result<Map<String, Object>> startExam(@PathVariable String examId, Authentication authentication) {
        try {
            String studentId = (String) authentication.getPrincipal();
            return Result.ok(examService.startExam(examId, studentId));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @Operation(summary = "学生提交答卷")
    @PostMapping("/submit")
    public Result<?> submitExam(@RequestBody Map<String, Object> params) {
        try {
            String examRecordId = (String) params.get("examRecordId");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answerList = (List<Map<String, Object>>) params.get("answers");
            List<LearnAnswerRecord> answers = new java.util.ArrayList<>();
            if (answerList != null) {
                for (Map<String, Object> a : answerList) {
                    LearnAnswerRecord ar = new LearnAnswerRecord();
                    ar.setQuestionId((String) a.get("questionId"));
                    ar.setStudentAnswer((String) a.get("studentAnswer"));
                    answers.add(ar);
                }
            }
            examService.submitExam(examRecordId, answers);
            return Result.ok("提交成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // === 教师批改 ===

    @Operation(summary = "查看考试的所有答卷")
    @GetMapping("/records/{examId}")
    public Result<List<LearnExamRecord>> examRecords(@PathVariable String examId) {
        return Result.ok(examService.getExamRecords(examId));
    }

    @Operation(summary = "查看答卷详情")
    @GetMapping("/record/{recordId}")
    public Result<LearnExamRecord> recordDetail(@PathVariable String recordId) {
        return Result.ok(examService.getRecordDetail(recordId));
    }

    @Operation(summary = "批改简答题")
    @PostMapping("/grade")
    public Result<?> grade(@RequestBody Map<String, Object> params) {
        String answerRecordId = (String) params.get("answerRecordId");
        int score = ((Number) params.get("score")).intValue();
        String comment = (String) params.get("comment");
        examService.gradeEssay(answerRecordId, score, comment);
        return Result.ok("批改成功");
    }

    @Operation(summary = "考试统计")
    @GetMapping("/statistics/{examId}")
    public Result<Map<String, Object>> statistics(@PathVariable String examId) {
        return Result.ok(examService.getExamStatistics(examId));
    }

    @Operation(summary = "考试统计（按班级分组查所有学生答题状态）")
    @GetMapping("/groupStats/{examId}")
    public Result<List<Map<String, Object>>> groupStats(@PathVariable String examId) {
        LearnExam exam = examService.getById(examId);
        if (exam == null) return Result.error("考试不存在");
        // 子考试：取 parentExamId；父考试或单班级：直接用 examId
        String targetId = exam.getParentExamId() != null ? exam.getParentExamId() : examId;
        List<Map<String, Object>> result = examService.getExamGroupStats(targetId, groupService, groupUserService, userService);
        return Result.ok(result);
    }

    @Operation(summary = "学生的考试记录")
    @GetMapping("/myRecords")
    public Result<List<LearnExamRecord>> myRecords(Authentication authentication) {
        String studentId = (String) authentication.getPrincipal();
        return Result.ok(examService.getStudentExamRecords(studentId));
    }

    @Operation(summary = "学生可参加的考试列表")
    @GetMapping("/studentExams")
    public Result<List<LearnExam>> studentExams(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();

        // 教师角色不能参加学生考试，返回空列表
        SysUser user = userService.getById(userId);
        if (user != null && "teacher".equals(user.getRoleCode())) {
            return Result.ok(List.of());
        }

        List<SysGroupUser> groupUsers = groupUserService.list(
                new LambdaQueryWrapper<SysGroupUser>().eq(SysGroupUser::getUserId, userId));
        List<String> groupIds = groupUsers.stream().map(SysGroupUser::getGroupId).toList();
        // 对于所有用户，排除自己发布的考试
        return Result.ok(examService.getStudentAvailableExams(groupIds, userId));
    }
}
