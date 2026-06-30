package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
    /**
     * 附件列表，按类型聚合
     * 格式: { images: ["url1", "url2"], audio: "url" }
     */
    private Map<String, Object> attachments;
}
