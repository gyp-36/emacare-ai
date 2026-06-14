package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 输入类型枚举
 */
@Getter
public enum InputType {
    TEXT(1, "文本"),
    VOICE(2, "语音"),
    FACE(3, "表情");

    private final int code;
    private final String description;

    InputType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static InputType fromCode(int code) {
        for (InputType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown InputType code: " + code);
    }
}