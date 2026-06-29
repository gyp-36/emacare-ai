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
 * Prompt 模板加载器，从 classpath:prompt/ 读取 .md 模板，支持 {placeholder} 替换。
 * 模板按名称缓存，避免重复读取。
 */
@Slf4j
@Component
public class PromptTemplateProvider {

    @Value("${emocare.prompt.location:classpath:prompt/}")
    private String promptLocation;

    private final Map<String, String> cache = new HashMap<>();

    /**
     * 渲染模板：加载 templateName.md，替换每个占位符
     *
     * @param templateName 模板文件名（不含 .md 后缀）
     * @param vars         占位符名→值的映射，{key} 会被替换为 value
     * @return 渲染后的文本
     */
    public String render(String templateName, Map<String, String> vars) {
        String template = load(templateName);
        if (template == null) {
            return "";
        }
        String result = template;
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue() != null ? entry.getValue() : "");
        }
        return result;
    }

    /**
     * 加载模板文件，带缓存
     */
    private String load(String templateName) {
        return cache.computeIfAbsent(templateName, this::readFromClasspath);
    }

    private String readFromClasspath(String templateName) {
        String path = templateName.startsWith("classpath:") ? templateName : promptLocation + templateName + ".md";
        String resourcePath = path.startsWith("classpath:") ? path.substring("classpath:".length()) : path;
        try (var in = new ClassPathResource(resourcePath).getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            log.warn("加载 prompt 模板失败: name={}, path={}", templateName, resourcePath, e);
            return null;
        }
    }
}
