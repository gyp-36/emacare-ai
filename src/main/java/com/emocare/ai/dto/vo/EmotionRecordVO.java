package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 情绪记录 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionRecordVO {
    private Long id;
    private Long userId;
    private Integer inputType;
    private String inputContent;
    private String textEmotion;
    private Double textConfidence;
    private String voiceEmotion;
    private Double voiceConfidence;
    private String faceEmotion;
    private Double faceConfidence;
    private String fusedEmotion;
    private RiskLevel riskLevel;
    private Double riskScore;
    private LocalDateTime createTime;
}
