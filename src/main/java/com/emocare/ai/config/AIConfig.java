package com.emocare.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI 服务密钥配置类
 * 【强制】所有密钥通过配置注入，禁止硬编码
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AIConfig {

    private DeepSeekConfig deepseek = new DeepSeekConfig();
    private IFLYTEKConfig iflytek = new IFLYTEKConfig();
    private DashScopeConfig dashscope = new DashScopeConfig();

    @Data
    public static class DeepSeekConfig {
        private String apiKey;
        private String model = "deepseek-v4-flash";
    }

    @Data
    public static class IFLYTEKConfig {
        private String appId;
        private String apiKey;
        private String apiSecret;
    }

    @Data
    public static class DashScopeConfig {
        private String apiKey;
        private String model = "qwen-vl-max";
        private String vlModel = "qwen-vl-max";
        private String voiceModel = "qwen3-omni-flash";
    }
}