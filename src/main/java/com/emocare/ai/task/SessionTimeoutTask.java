package com.emocare.ai.task;

import com.emocare.ai.entity.Conversation;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.service.SessionSummaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话超时自动汇总定时任务
 * 每 10 分钟执行一次，检查超时会话并自动汇总
 */
@Slf4j
@Component
public class SessionTimeoutTask {

    private final SessionSummaryService sessionSummaryService;
    private final ConversationMapper conversationMapper;

    @Value("${emotion.session.timeout-minutes:30}")
    private int timeoutMinutes;

    public SessionTimeoutTask(SessionSummaryService sessionSummaryService,
                           ConversationMapper conversationMapper) {
        this.sessionSummaryService = sessionSummaryService;
        this.conversationMapper = conversationMapper;
    }

    /**
     * 检查超时会话
     * 每 10 分钟执行一次
     */
    @Scheduled(fixedRate = 600000)  // 10 分钟
    @Transactional
    public void checkTimeoutSessions() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(timeoutMinutes);

        // 查询超时会话
        List<Conversation> timeoutSessions = conversationMapper.selectTimeoutConversations(threshold);

        if (timeoutSessions.isEmpty()) {
            return;
        }

        log.info("发现 {} 个超时会话", timeoutSessions.size());

        for (Conversation session : timeoutSessions) {
            try {
                // 生成会话汇总
                var report = sessionSummaryService.generateSessionSummary(session.getId());

                // 标记会话结束
                session.setStatus(2);  // 已结束
                session.setEndTime(LocalDateTime.now());
                conversationMapper.updateById(session);

                log.debug("超时会话 {} 已自动汇总", session.getId());
            } catch (Exception e) {
                log.error("超时会话 {} 处理失败: {}", session.getId(), e.getMessage());
            }
        }
    }
}
