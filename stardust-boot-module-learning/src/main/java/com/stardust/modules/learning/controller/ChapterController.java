package com.stardust.modules.learning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.api.Result;
import com.stardust.modules.learning.entity.LearnChapter;
import com.stardust.modules.learning.entity.LearnResource;
import com.stardust.modules.learning.mapper.LearnChapterMapper;
import com.stardust.modules.learning.mapper.LearnResourceMapper;
import com.stardust.modules.learning.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "章节与资源管理")
@RestController
@RequestMapping("/learn/chapter")
@RequiredArgsConstructor
public class ChapterController {

    private final LearnChapterMapper chapterMapper;
    private final LearnResourceMapper resourceMapper;
    private final com.stardust.modules.learning.service.ChapterService chapterService;

    @Operation(summary = "新增章节")
    @PostMapping("/add")
    public Result<?> add(@RequestBody LearnChapter chapter) {
        chapterService.saveChapter(chapter);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑章节")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody LearnChapter chapter) {
        chapterService.saveChapter(chapter);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除章节")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        chapterService.deleteChapter(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "获取章节树")
    @GetMapping("/tree/{courseId}")
    public Result<List<LearnChapter>> tree(@PathVariable String courseId) {
        return Result.ok(chapterService.getTree(courseId));
    }

    @Operation(summary = "新增资源")
    @PostMapping("/resource/add")
    public Result<LearnResource> addResource(@RequestBody LearnResource resource) {
        resourceMapper.insert(resource);
        return Result.ok("新增成功", resource);
    }

    @Operation(summary = "编辑资源")
    @PutMapping("/resource/edit")
    public Result<LearnResource> editResource(@RequestBody LearnResource resource) {
        resourceMapper.updateById(resource);
        return Result.ok("编辑成功", resource);
    }

    @Operation(summary = "删除资源")
    @DeleteMapping("/resource/{id}")
    public Result<?> deleteResource(@PathVariable String id) {
        resourceMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "获取章节的资源列表")
    @GetMapping("/resources/{chapterId}")
    public Result<List<LearnResource>> resources(@PathVariable String chapterId) {
        LambdaQueryWrapper<LearnResource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LearnResource::getChapterId, chapterId).orderByAsc(LearnResource::getSortNo);
        return Result.ok(resourceMapper.selectList(wrapper));
    }
}
