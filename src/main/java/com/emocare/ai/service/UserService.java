package com.emocare.ai.service;

import com.emocare.ai.dto.request.EmergencyContactRequest;
import com.emocare.ai.dto.request.LoginRequest;
import com.emocare.ai.dto.request.RegisterRequest;
import com.emocare.ai.dto.request.UpdateProfileRequest;
import com.emocare.ai.entity.User;
import com.emocare.ai.mapper.UserMapper;
import com.emocare.ai.security.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务
 * 【强制】所有用户数据查询必须携带 userId 进行隔离
 */
@Slf4j
@Service
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserService(UserMapper userMapper,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider jwtTokenProvider) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public User register(RegisterRequest request) {
        // 检查用户名是否存在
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

    public String login(LoginRequest request) {
        // 查询用户
        User user = userMapper.selectByUsername(request.getUsername());

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtTokenProvider.generateToken(user.getId());
        log.info("用户登录成功: {}", request.getUsername());
        return token;
    }

    /**
     * 根据用户 ID 获取用户信息
     */
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    /**
     * 更新用户信息
     */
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
        userMapper.updateById(user);
        log.info("用户信息更新成功: userId={}", userId);
        return user;
    }

    /**
     * 设置紧急联系人
     */
    public User setEmergencyContact(Long userId, EmergencyContactRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setEmergencyContact(request.getEmergencyContact());
        user.setEmergencyPhone(request.getEmergencyPhone());
        userMapper.updateById(user);
        log.info("紧急联系人设置成功: userId={}", userId);
        return user;
    }
}