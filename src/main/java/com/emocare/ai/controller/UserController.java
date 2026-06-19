package com.emocare.ai.controller;

import com.emocare.ai.dto.request.EmergencyContactRequest;
import com.emocare.ai.dto.request.LoginRequest;
import com.emocare.ai.dto.request.RegisterRequest;
import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.entity.User;
import com.emocare.ai.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return Result.success("注册成功", user);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        String token = userService.login(request);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        return Result.success("登录成功", data);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestParam Long userId) {
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@CurrentUser Long userId,
                                       @RequestBody UpdateProfileRequest request) {
        User user = userService.updateProfile(userId, request);
        return Result.success("更新成功", user);
    }

    @PutMapping("/emergency-contact")
    public Result<User> setEmergencyContact(@CurrentUser Long userId,
                                             @Valid @RequestBody EmergencyContactRequest request) {
        User user = userService.setEmergencyContact(userId, request);
        return Result.success("紧急联系人设置成功", user);
    }
}