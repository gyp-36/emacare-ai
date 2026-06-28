package com.emocare.ai.security;

import cn.dev33.satoken.stp.StpUtil;

/**
 * 安全工具类 - Sa-Token 集成
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户的 ID
     */
    public static Long getCurrentUserId() {
        return StpUtil.getLoginIdAsLong();
    }
}
