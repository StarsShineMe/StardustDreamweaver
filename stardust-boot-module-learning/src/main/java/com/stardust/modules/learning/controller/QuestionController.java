package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.LearnQuestion;
import com.stardust.modules.learning.entity.LearnQuestionChapter;
import com.stardust.modules.learning.mapper.LearnQuestionMapper;
import com.stardust.modules.learning.service.QuestionChapterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "题库管理")
@RestController
@RequestMapping("/learn/question")
@RequiredArgsConstructor
public class QuestionController {

    private final LearnQuestionMapper questionMapper;
    private final QuestionChapterService chapterService;

    // ==================== 章节管理（树形） ====================

    @Operation(summary = "获取章节树")
    @GetMapping("/chapter/tree")
    public Result<List<LearnQuestionChapter>> chapterTree() {
        String username = com.stardust.core.util.SecurityUtils.getCurrentUsername();
        return Result.ok(chapterService.getChapterTree(username));
    }

    @Operation(summary = "获取章节树 + 题目数量（抽题用）")
    @GetMapping("/chapter/questionTree")
    public Result<List<LearnQuestionChapter>> chapterQuestionTree() {
        String username = com.stardust.core.util.SecurityUtils.getCurrentUsername();
        return Result.ok(chapterService.getChapterQuestionTree(username));
    }

    @Operation(summary = "新增章节")
    @PostMapping("/chapter/add")
    public Result<?> addChapter(@RequestBody LearnQuestionChapter chapter) {
        if (chapter.getParentId() == null) chapter.setParentId("0");
        if (chapter.getSortNo() == null) chapter.setSortNo(0);
        chapterService.save(chapter);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑章节")
    @PutMapping("/chapter/edit")
    public Result<?> editChapter(@RequestBody LearnQuestionChapter chapter) {
        chapterService.updateById(chapter);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除章节")
    @DeleteMapping("/chapter/{id}")
    public Result<?> deleteChapter(@PathVariable String id) {
        chapterService.removeById(id);
        return Result.ok("删除成功");
    }

    // ==================== 题目 CRUD ====================

    @Operation(summary = "分页查询题目")
    @GetMapping("/list")
    public Result<IPage<LearnQuestion>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String chapterId,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        Page<LearnQuestion> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnQuestion> wrapper = new LambdaQueryWrapper<>();

        // 数据隔离：只查询当前用户的题目
        String username = com.stardust.core.util.SecurityUtils.getCurrentUsername();
        wrapper.eq(LearnQuestion::getCreateBy, username);
        if (StringUtils.hasText(chapterId)) {
            wrapper.eq(LearnQuestion::getChapterId, chapterId);
        }
        if (StringUtils.hasText(questionType)) {
            wrapper.eq(LearnQuestion::getQuestionType, questionType);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(LearnQuestion::getQuestionContent, keyword);
        }
        wrapper.orderByDesc(LearnQuestion::getCreateTime);
        return Result.ok(questionMapper.selectPage(page, wrapper));
    }

    @Operation(summary = "题目详情")
    @GetMapping("/{id}")
    public Result<LearnQuestion> detail(@PathVariable String id) {
        return Result.ok(questionMapper.selectById(id));
    }

    @Operation(summary = "新增题目")
    @PostMapping("/add")
    public Result<?> add(@RequestBody LearnQuestion question) {
        questionMapper.insert(question);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑题目")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody LearnQuestion question) {
        questionMapper.updateById(question);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除题目")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        questionMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    // ==================== 随机抽题 ====================

    @Operation(summary = "按章节随机抽取题目")
    @PostMapping("/randomSelect")
    public Result<List<LearnQuestion>> randomSelect(@RequestBody Map<String, Object> params) {
        String username = com.stardust.core.util.SecurityUtils.getCurrentUsername();
        String chapterId = (String) params.get("chapterId");
        String questionType = (String) params.get("questionType");
        int count = params.get("count") != null ? ((Number) params.get("count")).intValue() : 10;

        List<LearnQuestion> questions;
        if (StringUtils.hasText(chapterId)) {
            questions = chapterService.randomSelectByChapter(chapterId, questionType, count, username);
        } else {
            questions = chapterService.randomSelectAll(questionType, count, username);
        }
        return Result.ok(questions);
    }
}
