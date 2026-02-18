package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.LearnQuestion;
import com.stardust.modules.learning.entity.LearnQuestionCategory;
import com.stardust.modules.learning.mapper.LearnQuestionMapper;
import com.stardust.modules.learning.service.QuestionCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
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
    private final QuestionCategoryService categoryService;

    // === 题库分类（树形） ===

    @Operation(summary = "获取分类树")
    @GetMapping("/category/tree")
    public Result<List<LearnQuestionCategory>> categoryTree(Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();
        return Result.ok(categoryService.getCategoryTree(teacherId));
    }

    @Operation(summary = "获取分类树 + 题目数量（抽题用）")
    @GetMapping("/category/questionTree")
    public Result<List<LearnQuestionCategory>> categoryQuestionTree(Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();
        return Result.ok(categoryService.getCategoryQuestionTree(teacherId));
    }

    @Operation(summary = "新增分类")
    @PostMapping("/category/add")
    public Result<?> addCategory(@RequestBody LearnQuestionCategory cat, Authentication authentication) {
        cat.setTeacherId((String) authentication.getPrincipal());
        categoryService.save(cat);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑分类")
    @PutMapping("/category/edit")
    public Result<?> editCategory(@RequestBody LearnQuestionCategory cat) {
        categoryService.updateById(cat);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/category/{id}")
    public Result<?> deleteCategory(@PathVariable String id) {
        categoryService.removeById(id);
        return Result.ok("删除成功");
    }

    // === 题目 CRUD ===

    @Operation(summary = "分页查询题目")
    @GetMapping("/list")
    public Result<IPage<LearnQuestion>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String questionType,
            @RequestParam(required = false) String keyword,
            Authentication authentication) {
        Page<LearnQuestion> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<LearnQuestion> wrapper = new LambdaQueryWrapper<>();
        
        // 数据隔离：只查询当前教师的题目
        String teacherId = (String) authentication.getPrincipal();
        wrapper.eq(LearnQuestion::getTeacherId, teacherId);
        if (StringUtils.hasText(categoryId)) {
            wrapper.eq(LearnQuestion::getCategoryId, categoryId);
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
    public Result<?> add(@RequestBody LearnQuestion question, Authentication authentication) {
        question.setTeacherId((String) authentication.getPrincipal());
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

    // === 随机抽题 ===

    @Operation(summary = "按分类随机抽取题目")
    @PostMapping("/randomSelect")
    public Result<List<LearnQuestion>> randomSelect(@RequestBody Map<String, Object> params, Authentication authentication) {
        String teacherId = (String) authentication.getPrincipal();
        String categoryId = (String) params.get("categoryId");
        String questionType = (String) params.get("questionType");
        int count = params.get("count") != null ? ((Number) params.get("count")).intValue() : 10;

        List<LearnQuestion> questions;
        if (StringUtils.hasText(categoryId)) {
            questions = categoryService.randomSelectByCategory(categoryId, questionType, count, teacherId);
        } else {
            questions = categoryService.randomSelectAll(questionType, count, teacherId);
        }
        return Result.ok(questions);
    }
}
