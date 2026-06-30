package com.emocare.ai.dto.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 笔记 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String title;
    private String content;
    private String emotionType;
    private BigDecimal emotionConfidence;
    private Integer riskLevel;
    private String analysisResult;
    private LocalDateTime createTime;
}
