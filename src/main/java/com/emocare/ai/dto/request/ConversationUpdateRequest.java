package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 更新对话请求
 */
@Data
public class ConversationUpdateRequest {
    private String title;
    private Integer status;
}