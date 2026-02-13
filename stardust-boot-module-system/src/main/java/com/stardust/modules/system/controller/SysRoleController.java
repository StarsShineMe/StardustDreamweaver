package com.stardust.modules.system.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysRole;
import com.stardust.modules.system.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @Operation(summary = "获取所有角色")
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.ok(roleService.list());
    }

    @Operation(summary = "新增角色")
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysRole role) {
        roleService.save(role);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑角色")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysRole role) {
        roleService.updateById(role);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        roleService.removeById(id);
        return Result.ok("删除成功");
    }
}
