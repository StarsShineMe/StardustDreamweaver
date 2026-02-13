package com.stardust.modules.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysNotice;
import com.stardust.modules.system.service.SysNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@Tag(name = "通知公告")
@RestController
@RequestMapping("/sys/notice")
@RequiredArgsConstructor
public class SysNoticeController {

    private final SysNoticeService noticeService;

    @Operation(summary = "分页查询通知（管理）")
    @GetMapping("/list")
    public Result<IPage<SysNotice>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(noticeService.pageList(pageNo, pageSize, keyword));
    }

    @Operation(summary = "获取已发布通知（前端用）")
    @GetMapping("/published")
    public Result<IPage<SysNotice>> published(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            Authentication authentication) {
        String roleCode = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst().map(a -> a.replace("ROLE_", "").toLowerCase()).orElse("student");
        return Result.ok(noticeService.getPublishedNotices(pageNo, pageSize, roleCode));
    }

    @PostMapping("/add")
    public Result<?> add(@RequestBody SysNotice notice, Authentication authentication) {
        notice.setPublisherId((String) authentication.getPrincipal());
        noticeService.save(notice);
        return Result.ok("新增成功");
    }

    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysNotice notice) {
        noticeService.updateById(notice);
        return Result.ok("编辑成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        noticeService.removeById(id);
        return Result.ok("删除成功");
    }
}
