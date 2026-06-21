package com.emocare.ai.service;

import com.emocare.ai.dto.request.LoginRequest;
import com.emocare.ai.dto.request.RegisterRequest;
import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    User register(RegisterRequest request);

    /**
     * 用户登录
     * @return JWT token
     */
    String login(LoginRequest request);

    /**
     * 根据用户 ID 获取用户信息
     */
    User getUserById(Long userId);

    /**
     * 更新用户信息（包含紧急联系人）
     */
    User updateProfile(Long userId, UpdateProfileRequest request);
}
