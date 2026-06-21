package com.emocare.ai.dto.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 心理健康报告 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportVO {
    private Long id;
    private Integer type;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String emotionSummary;
    private String trendAnalysis;
    private String advice;
    private LocalDateTime createTime;
}
