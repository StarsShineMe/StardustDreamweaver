package com.stardust.modules.system.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysMenu;
import com.stardust.modules.system.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单管理（动态路由核心接口）
 */
@Tag(name = "菜单管理")
@RestController
@RequestMapping("/sys/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @Operation(summary = "获取当前用户菜单树（动态路由用）")
    @GetMapping("/userMenus")
    public Result<List<SysMenu>> getUserMenus(Authentication authentication) {
        String roleCode = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .map(a -> a.replace("ROLE_", "").toLowerCase())
                .orElse("student");
        return Result.ok(menuService.getUserMenuTree(roleCode));
    }

    @Operation(summary = "获取所有菜单树（管理员用）")
    @GetMapping("/tree")
    public Result<List<SysMenu>> getAllMenuTree() {
        return Result.ok(menuService.getAllMenuTree());
    }

    @Operation(summary = "新增菜单")
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysMenu menu) {
        menuService.save(menu);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑菜单")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysMenu menu) {
        menuService.updateById(menu);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        menuService.removeById(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "保存角色权限")
    @PostMapping("/saveRoleMenus")
    public Result<?> saveRoleMenus(@RequestBody Map<String, Object> params) {
        String roleId = (String) params.get("roleId");
        @SuppressWarnings("unchecked")
        List<String> menuIds = (List<String>) params.get("menuIds");
        menuService.saveRoleMenus(roleId, menuIds);
        return Result.ok("保存成功");
    }

    @Operation(summary = "获取角色权限ID列表")
    @GetMapping("/getRoleMenuIds/{roleId}")
    public Result<List<String>> getRoleMenuIds(@PathVariable String roleId) {
        return Result.ok(menuService.getRoleMenuIds(roleId));
    }
}
