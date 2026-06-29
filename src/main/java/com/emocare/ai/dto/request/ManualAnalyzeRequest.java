package com.emocare.ai.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 手动分析请求
 */
@Data
public class ManualAnalyzeRequest {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long conversationId;
}