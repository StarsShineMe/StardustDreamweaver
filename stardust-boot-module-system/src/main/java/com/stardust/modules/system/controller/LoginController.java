package com.stardust.modules.system.controller;

import com.stardust.common.api.Result;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 登录控制器
 */
@Tag(name = "登录管理")
@RestController
@RequestMapping("/sys")
@RequiredArgsConstructor
public class LoginController {

    private final SysUserService userService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        Map<String, Object> result = userService.login(username, password);
        return Result.ok("登录成功", result);
    }

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        userService.register(user);
        return Result.ok("注册成功");
    }
}
