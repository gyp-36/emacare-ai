package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 文件类型枚举
 */
@Getter
public enum FileType {
    DOCUMENT(1, "文档"),
    VOICE(2, "语音"),
    IMAGE(3, "图片");

    private final int code;
    private final String description;

    FileType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static FileType fromCode(int code) {
        for (FileType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown FileType code: " + code);
    }
}