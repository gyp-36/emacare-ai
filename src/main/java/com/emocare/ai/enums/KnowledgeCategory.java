package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 知识类别枚举
 */
@Getter
public enum KnowledgeCategory {
    TECHNIQUE(1, "技巧"),
    TERM(2, "术语"),
    RELAXATION(3, "放松"),
    CRISIS(4, "危机");

    private final int code;
    private final String description;

    KnowledgeCategory(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static KnowledgeCategory fromCode(int code) {
        for (KnowledgeCategory category : values()) {
            if (category.code == code) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown KnowledgeCategory code: " + code);
    }
}