package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 风险等级枚举
 */
@Getter
public enum RiskLevel {
    LOW(1, "低风险"),
    MEDIUM(2, "中风险"),
    HIGH(3, "高风险"),
    CRISIS(4, "危机");

    private final int code;
    private final String description;

    RiskLevel(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static RiskLevel fromCode(int code) {
        for (RiskLevel level : values()) {
            if (level.code == code) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown RiskLevel code: " + code);
    }
}