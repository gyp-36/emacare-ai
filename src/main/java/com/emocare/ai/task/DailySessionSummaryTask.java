package com.emocare.ai.task;

import com.emocare.ai.entity.Conversation;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.service.SessionSummaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日会话汇总定时任务
 * 每天凌晨 2:00 执行
 */
@Slf4j
@Component
public class DailySessionSummaryTask {

    private final SessionSummaryService sessionSummaryService;
    private final ConversationMapper conversationMapper;

    public DailySessionSummaryTask(SessionSummaryService sessionSummaryService,
                                 ConversationMapper conversationMapper) {
        this.sessionSummaryService = sessionSummaryService;
        this.conversationMapper = conversationMapper;
    }

    /**
     * 每日批量处理
     * 每天凌晨 2:00 执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyBatchProcess() {
        log.info("========== 开始执行每日会话汇总任务 ==========");

        LocalDate yesterday = LocalDate.now().minusDays(1);

        // 1. 查询昨日结束的会话
        List<Conversation> endedConversations = conversationMapper.selectEndedConversations(yesterday);
        log.info("昨日结束的会话数: {}", endedConversations.size());

        // 2. 为每个会话生成汇总
        int successCount = 0;
        int failCount = 0;

        for (Conversation conversation : endedConversations) {
            try {
                var report = sessionSummaryService.generateSessionSummary(conversation.getId());
                if (report != null) {
                    successCount++;
                    log.debug("会话 {} 汇总成功", conversation.getId());
                }
            } catch (Exception e) {
                failCount++;
                log.error("会话 {} 汇总失败: {}", conversation.getId(), e.getMessage());
            }
        }

        log.info("========== 每日会话汇总任务完成 ==========");
        log.info("成功: {}, 失败: {}", successCount, failCount);
    }
}
