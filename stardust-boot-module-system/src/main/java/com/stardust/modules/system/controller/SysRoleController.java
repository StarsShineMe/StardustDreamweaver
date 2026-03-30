package com.stardust.modules.system.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysRole;
import com.stardust.modules.system.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stardust.modules.system.entity.SysRoleMenu;
import com.stardust.modules.system.service.SysRoleMenuService;
import lombok.Data;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

import java.util.List;

@Tag(name = "角色管理")
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
public class SysRoleController {
    private final SysRoleService roleService;
    private final SysRoleMenuService roleMenuService;

    @Data
    public static class RolePermissionDTO {
        private String roleId;
        private List<String> menuIds;
    }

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

    @Operation(summary = "获取角色权限")
    @GetMapping("/permissions/{roleId}")
    public Result<List<String>> getRolePermissions(@PathVariable String roleId) {
        List<SysRoleMenu> roleMenus = roleMenuService.list(new QueryWrapper<SysRoleMenu>().eq("role_id", roleId));
        List<String> menuIds = roleMenus.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
        return Result.ok(menuIds);
    }

    @Operation(summary = "保存角色权限")
    @PostMapping("/permissions")
    public Result<?> saveRolePermissions(@RequestBody RolePermissionDTO dto) {
        roleMenuService.remove(new QueryWrapper<SysRoleMenu>().eq("role_id", dto.getRoleId()));
        if (dto.getMenuIds() != null && !dto.getMenuIds().isEmpty()) {
            List<SysRoleMenu> list = new ArrayList<>();
            for (String menuId : dto.getMenuIds()) {
                SysRoleMenu srm = new SysRoleMenu();
                srm.setRoleId(dto.getRoleId());
                srm.setMenuId(menuId);
                list.add(srm);
            }
            roleMenuService.saveBatch(list);
        }
        return Result.ok("保存成功");
    }
}
