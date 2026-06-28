package com.emocare.ai.service;

import com.emocare.ai.dto.request.LoginRequest;
import com.emocare.ai.dto.request.RegisterRequest;
import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.entity.User;
import org.springframework.web.multipart.MultipartFile;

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
     * @return token
     */
    String login(LoginRequest request);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 根据用户 ID 获取用户信息
     */
    User getUserById(Long userId);

    /**
     * 更新用户信息（包含紧急联系人）
     */
    User updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param file 头像文件
     * @return 头像URL
     */
    String uploadAvatar(Long userId, MultipartFile file);
}
