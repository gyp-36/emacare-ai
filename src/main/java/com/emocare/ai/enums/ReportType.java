package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 报告类型枚举
 */
@Getter
public enum ReportType {
    WEEKLY(1, "周报"),
    MONTHLY(2, "月报");

    private final int code;
    private final String description;

    ReportType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ReportType fromCode(int code) {
        for (ReportType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ReportType code: " + code);
    }
}