package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 疏导内容类型枚举
 */
@Getter
public enum ComfortType {
    TEXT(1, "文案"),
    RELAXATION(2, "放松方案"),
    ADVICE(3, "建议");

    private final int code;
    private final String description;

    ComfortType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ComfortType fromCode(int code) {
        for (ComfortType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ComfortType code: " + code);
    }
}