package com.stardust.modules.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @Operation(summary = "分页查询用户")
    @GetMapping("/list")
    public Result<IPage<SysUser>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleCode) {
        return Result.ok(userService.pageList(pageNo, pageSize, keyword, roleCode));
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable String id) {
        return Result.ok(userService.getById(id));
    }

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysUser user) {
        userService.register(user);
        return Result.ok("新增成功");
    }

    @Operation(summary = "编辑用户")
    @PutMapping("/edit")
    public Result<?> edit(@RequestBody SysUser user) {
        user.setPassword(null); // 编辑时不修改密码
        userService.updateById(user);
        return Result.ok("编辑成功");
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) {
        userService.removeById(id);
        return Result.ok("删除成功");
    }

    @Operation(summary = "重置密码")
    @PutMapping("/resetPassword/{id}")
    public Result<?> resetPassword(@PathVariable String id) {
        userService.resetPassword(id);
        return Result.ok("密码已重置为 123456");
    }

    @Operation(summary = "修改密码")
    @PutMapping("/changePassword")
    public Result<?> changePassword(@RequestBody java.util.Map<String, String> params,
                                     Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        userService.changePassword(userId, params.get("oldPassword"), params.get("newPassword"));
        return Result.ok("修改成功");
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/info")
    public Result<SysUser> getUserInfo(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        SysUser user = userService.getById(userId);
        if (user != null) user.setPassword(null);
        return Result.ok(user);
    }

    @Operation(summary = "用户公开资料（脱敏）")
    @GetMapping("/public/{id}")
    public Result<Map<String, Object>> publicProfile(@PathVariable String id) {
        SysUser u = userService.getById(id);
        if (u == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("realname", u.getRealname());
        m.put("avatar", u.getAvatar());
        m.put("roleCode", u.getRoleCode());
        return Result.ok(m);
    }

    @Operation(summary = "更新当前用户资料")
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody SysUser patch, Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        userService.updateOwnProfile(userId, patch);
        return Result.ok("保存成功");
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/changeStatus/{id}/{status}")
    public Result<?> changeStatus(@PathVariable String id, @PathVariable Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        userService.updateById(user);
        return Result.ok("操作成功");
    }
}
