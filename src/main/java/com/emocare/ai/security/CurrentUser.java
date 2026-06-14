package com.emocare.ai.security;

import java.lang.annotation.*;

/**
 * 获取当前登录用户 ID 的注解
 * 使用方式：public Result getUser(@CurrentUser Long userId)
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
}