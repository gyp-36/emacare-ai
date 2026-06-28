package com.emocare.ai.service.impl;

import com.emocare.ai.dto.request.LoginRequest;
import com.emocare.ai.dto.request.RegisterRequest;
import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.entity.User;
import com.emocare.ai.mapper.UserMapper;
import com.emocare.ai.service.MinIOService;
import com.emocare.ai.service.UserService;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private static final List<String> ALLOWED_AVATAR_TYPES = Arrays.asList("image/jpeg", "image/png", "image/jpg", "image/gif");
    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024; // 5MB

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final MinIOService minIOService;

    public UserServiceImpl(UserMapper userMapper,
                           PasswordEncoder passwordEncoder,
                           MinIOService minIOService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.minIOService = minIOService;
    }

    @Override
    public User register(RegisterRequest request) {
        if (userMapper.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        userMapper.insert(user);
        log.info("用户注册成功: {}", request.getUsername());
        return user;
    }

    @Override
    public String login(LoginRequest request) {
        User user = userMapper.selectByUsername(request.getUsername());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 使用 Sa-Token 登录
        StpUtil.login(user.getId());
        String token = StpUtil.getTokenValue();
        log.info("用户登录成功: {}", request.getUsername());
        return token;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmergencyContact() != null) {
            user.setEmergencyContact(request.getEmergencyContact());
        }
        if (request.getEmergencyPhone() != null) {
            user.setEmergencyPhone(request.getEmergencyPhone());
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender().getCode());
        }
        if (request.getBirthDate() != null) {
            user.setBirthDate(request.getBirthDate());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            user.setCity(request.getCity());
        }
        userMapper.updateById(user);
        log.info("用户信息更新成功: userId={}", userId);
        return user;
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("头像文件不能为空");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_AVATAR_TYPES.contains(contentType.toLowerCase())) {
            throw new RuntimeException("只支持 JPG、PNG、GIF 格式的图片");
        }

        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new RuntimeException("头像文件大小不能超过 5MB");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String objectName = String.format("avatar/%d/%s%s", userId, UUID.randomUUID().toString().replace("-", ""), extension);

        try {
            InputStream inputStream = file.getInputStream();
            minIOService.uploadFile(objectName, inputStream, file.getSize(), contentType);

            // 删除旧头像
            String oldAvatar = user.getAvatar();
            if (oldAvatar != null && !oldAvatar.isEmpty()) {
                try {
                    String oldObjectName = extractObjectNameFromUrl(oldAvatar);
                    minIOService.deleteFile(oldObjectName);
                } catch (Exception e) {
                    log.warn("删除旧头像失败: {}", oldAvatar, e);
                }
            }

            // 生成 7 天过期的预签名 URL，供前端直接渲染
            String avatarUrl = minIOService.getPresignedUrl(objectName, 7 * 24 * 60 * 60);

            // 更新用户头像
            user.setAvatar(avatarUrl);
            userMapper.updateById(user);
            log.info("头像上传成功: userId={}, avatarUrl={}", userId, avatarUrl);
            return avatarUrl;
        } catch (Exception e) {
            log.error("头像上传失败: userId={}", userId, e);
            throw new RuntimeException("头像上传失败: " + e.getMessage(), e);
        }
    }

    private String extractObjectNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        // 去掉预签名 URL 的查询参数
        int queryIdx = url.indexOf('?');
        if (queryIdx > 0) {
            url = url.substring(0, queryIdx);
        }
        int bucketIndex = url.indexOf("/avatar/");
        if (bucketIndex > 0) {
            return url.substring(bucketIndex + 1);
        }
        return url;
    }
}
