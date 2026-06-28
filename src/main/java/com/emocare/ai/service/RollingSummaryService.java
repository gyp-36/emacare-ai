package com.emocare.ai.service;

/**
 * 会话滚动摘要服务。每 N 条用户消息生成一次,作为聊天与指标 LLM 的共享上下文。
 */
public interface RollingSummaryService {

    /**
     * 检查当前会话是否应触发摘要更新(基于 trigger-every 与 lastUserMsgCount)。
     */
    boolean shouldUpdate(Long conversationId);

    /**
     * 同步触发一次摘要生成。失败时返回 false,不影响主链路。
     */
    boolean generateNow(Long conversationId);

    /**
     * 用户消息持久化后调用:递增计数并按需异步触发摘要。
     */
    void onUserMessagePersisted(Long conversationId);
}