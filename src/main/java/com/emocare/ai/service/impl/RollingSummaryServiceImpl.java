package com.emocare.ai.service.impl;

import com.emocare.ai.entity.Conversation;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.service.RollingSummaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class RollingSummaryServiceImpl implements RollingSummaryService {

    private static final String SUMMARY_SYSTEM = """
            你是会话摘要助手。基于以下对话历史,输出一段不超过 600 字的中文滚动摘要,包含:
            1. 用户当前核心困扰;
            2. 情绪变化轨迹(近 5 条);
            3. 已识别的风险信号;
            4. 正在尝试的应对策略。
            仅输出摘要正文,不要 JSON、不要列表符号。
            """;

    private final ConversationMapper conversationMapper;
    private final ChatClient chatClient;

    @Value("${emocare.rolling-summary.trigger-every:5}")
    private int triggerEvery;

    @Value("${emocare.rolling-summary.max-chars:800}")
    private int maxChars;

    /** 测试用构造器 */
    public RollingSummaryServiceImpl(ConversationMapper mapper, ChatClient client, int triggerEvery, int maxChars) {
        this.conversationMapper = mapper;
        this.chatClient = client;
        this.triggerEvery = triggerEvery;
        this.maxChars = maxChars;
    }

    /** 生产用构造器(Spring 注入) */
    @Autowired
    public RollingSummaryServiceImpl(ConversationMapper conversationMapper, ChatClient.Builder builder) {
        this.conversationMapper = conversationMapper;
        this.chatClient = builder.build();
    }

    @Override
    public boolean shouldUpdate(Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        if (c == null) return false;
        Integer count = c.getLastUserMsgCount();
        return count != null && count > 0 && count % triggerEvery == 0;
    }

    @Override
    public boolean generateNow(Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        if (c == null) return false;

        String summary;
        try {
            List<String> chunks = chatClient.prompt()
                    .system(SUMMARY_SYSTEM)
                    .user("会话 ID: " + conversationId + "\n请基于最近对话生成滚动摘要。")
                    .stream()
                    .content()
                    .collectList()
                    .block(Duration.ofSeconds(8));
            summary = chunks == null ? null : String.join("", chunks);
            if (summary == null || summary.isBlank()) {
                return false;
            }
        } catch (Exception e) {
            log.warn("滚动摘要生成失败: conversationId={}, err={}", conversationId, e.getMessage());
            return false;
        }

        if (summary.length() > maxChars) {
            summary = summary.substring(0, maxChars);
        }

        c.setRollingSummary(summary);
        c.setRollingSummaryAt(LocalDateTime.now());
        c.setLastUserMsgCount(0);
        conversationMapper.updateById(c);
        log.info("滚动摘要已更新: conversationId={}, len={}", conversationId, summary.length());
        return true;
    }

    @Override
    @Async("taskExecutor")
    public void onUserMessagePersisted(Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        if (c == null) return;
        c.setLastUserMsgCount((c.getLastUserMsgCount() == null ? 0 : c.getLastUserMsgCount()) + 1);
        conversationMapper.updateById(c);
        if (shouldUpdate(conversationId)) {
            generateNow(conversationId);
        }
    }
}