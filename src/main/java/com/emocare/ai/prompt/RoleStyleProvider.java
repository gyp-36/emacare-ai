package com.emocare.ai.prompt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 按风险等级加载角色风格片段。配置见 application.yml:emocare.role-style.by-risk。
 */
@Slf4j
@Component
public class RoleStyleProvider {

    private static final int LOW = 1;
    private static final int MEDIUM = 2;
    private static final int HIGH = 3;
    private static final int CRISIS = 4;

    @Value("${emocare.role-style.enabled:true}")
    private boolean enabled;

    @Value("${emocare.role-style.by-risk.low:classpath:role-style/empathy.md}")
    private String lowResource;

    @Value("${emocare.role-style.by-risk.medium:classpath:role-style/cognitive.md}")
    private String mediumResource;

    @Value("${emocare.role-style.by-risk.high:classpath:role-style/coach.md}")
    private String highResource;

    @Value("${emocare.role-style.by-risk.crisis:classpath:role-style/crisis.md}")
    private String crisisResource;

    private final Map<Integer, String> cache = new HashMap<>();

    /**
     * 按 riskLevel 返回角色片段。未知值或加载失败时降级到 low。
     */
    public String render(int riskLevel) {
        if (!enabled) {
            return "";
        }
        return cache.computeIfAbsent(riskLevel, this::load);
    }

    private String load(int riskLevel) {
        String resource = pickResource(riskLevel);
        String path = resource.startsWith("classpath:") ? resource.substring("classpath:".length()) : resource;
        try (var in = new ClassPathResource(path).getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            log.warn("加载角色片段失败: resource={}, riskLevel={}, 降级到 low", resource, riskLevel, e);
            if (riskLevel != LOW) {
                return load(LOW);
            }
            return "";
        }
    }

    private String pickResource(int riskLevel) {
        return switch (riskLevel) {
            case CRISIS -> crisisResource;
            case HIGH -> highResource;
            case MEDIUM -> mediumResource;
            default -> lowResource;
        };
    }
}