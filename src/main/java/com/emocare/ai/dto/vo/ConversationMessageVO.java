package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 对话消息 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationMessageVO {
    private Long id;
    private Long conversationId;
    private Long userId;
    private Integer role;
    private Integer contentType;
    private String textContent;
    private String emotionType;
    private BigDecimal emotionConfidence;
    private RiskLevel riskLevel;
    private String analysisSource;
    private LocalDateTime createTime;
}
