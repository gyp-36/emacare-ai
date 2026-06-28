package com.emocare.ai.dto.request;

import com.emocare.ai.enums.Gender;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 更新用户信息请求（包含紧急联系人）
 */
@Data
public class UpdateProfileRequest {
    private String email;
    private String phone;
    private String emergencyContact;
    private String emergencyPhone;
    private String realName;
    private Gender gender;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;
    private String avatar;
    @Size(max = 500, message = "个人简介不能超过 500 字")
    private String bio;
    @Size(max = 50, message = "城市名称不能超过 50 字")
    private String city;
}