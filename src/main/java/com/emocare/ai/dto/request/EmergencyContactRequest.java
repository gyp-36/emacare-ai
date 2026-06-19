package com.emocare.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 设置紧急联系人请求
 */
@Data
public class EmergencyContactRequest {
    @NotBlank(message = "紧急联系人姓名不能为空")
    private String emergencyContact;

    @NotBlank(message = "紧急联系人电话不能为空")
    private String emergencyPhone;
}
