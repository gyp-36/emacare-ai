package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 文本分析请求（text/fuse 接口共用）
 */
@Data
public class TextAnalysisRequest {
    private String textContent;
}