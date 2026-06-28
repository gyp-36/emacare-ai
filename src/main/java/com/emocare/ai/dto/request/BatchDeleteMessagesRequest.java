package com.emocare.ai.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
public class BatchDeleteMessagesRequest {
    @NotNull(message = "ids 不能为空")
    private List<Long> ids;
}
