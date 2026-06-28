package com.emocare.ai.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * 性别枚举
 */
@Getter
public enum Gender {
    UNDEFINED(0, "未知"),
    MALE(1, "男"),
    FEMALE(2, "女");

    @JsonValue
    private final int code;
    private final String description;

    Gender(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static Gender fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(g -> g.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("非法性别值: " + code));
    }
}