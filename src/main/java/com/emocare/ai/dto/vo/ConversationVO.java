package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 对话会话 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationVO {
    private Long id;
    private Long userId;
    private String title;
    private Integer status;
    private String emotionType;
    private RiskLevel riskLevel;
    private Integer messageCount;
    private LocalDateTime lastMessageTime;
    private LocalDateTime createTime;
}
