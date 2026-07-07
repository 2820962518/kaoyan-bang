package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.entity.SysUser;
import com.example.demo.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> body) {
        SysUser user = authService.login(body.get("username"), body.get("password"));
        if (user == null) return Result.fail("用户名或密码错误，或帐号已被禁用");
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("role", user.getRole());
        data.put("avatar", user.getAvatar());
        data.put("targetScore", user.getTargetScore());
        data.put("targetMajor", user.getTargetMajor());
        return Result.ok(data);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        SysUser saved = authService.register(user);
        if (saved == null) return Result.fail("用户名已存在");
        return Result.ok("注册成功");
    }
}
