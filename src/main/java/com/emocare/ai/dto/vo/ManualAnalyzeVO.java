package com.emocare.ai.dto.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.Map;

/**
 * 手动分析结果 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ManualAnalyzeVO {
    private Long reportId;
    private Map<String, Object> emotionSummary;
    private String trendAnalysis;
    private String advice;
    private LocalDate periodStart;
    private LocalDate periodEnd;
}
