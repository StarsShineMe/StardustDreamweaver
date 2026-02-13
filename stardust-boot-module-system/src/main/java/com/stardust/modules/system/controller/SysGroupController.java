package com.stardust.modules.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysGroup;
import com.stardust.modules.system.entity.SysGroupUser;
import com.stardust.modules.system.service.SysGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "组管理")
@RestController
@RequestMapping("/sys/group")
@RequiredArgsConstructor
public class SysGroupController {

    private final SysGroupService groupService;

    @Operation(summary = "分页查询组")
    @GetMapping("/list")
    public Result<IPage<SysGroup>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.ok(groupService.pageList(pageNo, pageSize, keyword));
    }

    @Operation(summary = "获取组详情（含成员）")
    @GetMapping("/{id}")
    public Result<SysGroup> detail(@PathVariable String id) {
        return Result.ok(groupService.getGroupDetail(id));
    }

    @Operation(summary = "新增组")
    @PostMapping("/add")
    public Result<SysGroup> add(@RequestBody SysGroup group) {
        groupService.save(group);
        return Result.ok(group);
    }

    @Operation(summary = "编辑组")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysGroup group) {
        groupService.updateById(group);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除组")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        groupService.removeById(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "更新组成员")
    @PutMapping("/{groupId}/members")
    public Result<?> updateMembers(@PathVariable String groupId, @RequestBody List<SysGroupUser> members) {
        groupService.updateMembers(groupId, members);
        return Result.ok("更新成功");
    }

    @Operation(summary = "添加组成员")
    @PostMapping("/{groupId}/members")
    public Result<?> addMembers(@PathVariable String groupId, @RequestBody List<SysGroupUser> members) {
        groupService.addMembers(groupId, members);
        return Result.ok("添加成功");
    }

    @Operation(summary = "移除组成员")
    @DeleteMapping("/{groupId}/members/{userId}")
    public Result<?> removeMember(@PathVariable String groupId, @PathVariable String userId) {
        groupService.removeMember(groupId, userId);
        return Result.ok("移除成功");
    }

    @Operation(summary = "获取我所在的组")
    @GetMapping("/myGroups")
    public Result<List<SysGroup>> myGroups(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return Result.ok(groupService.getGroupsByUserId(userId));
    }
}
