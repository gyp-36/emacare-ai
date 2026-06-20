package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 更新用户信息请求（包含紧急联系人）
 */
@Data
public class UpdateProfileRequest {
    private String email;
    private String phone;
    private String emergencyContact;
    private String emergencyPhone;
}
