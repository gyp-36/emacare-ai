-- =====================================================
-- V2: 添加分析来源和会话结束时间字段
-- =====================================================

-- 为 ec_conversation_message 添加分析来源标记字段
ALTER TABLE ec_conversation_message
ADD COLUMN IF NOT EXISTS analysis_source VARCHAR(20) DEFAULT 'AI';

COMMENT ON COLUMN ec_conversation_message.analysis_source IS '分析来源：KNOWLEDGE=知识库, AI=AI分析';

CREATE INDEX IF NOT EXISTS idx_conversation_message_analysis_source
ON ec_conversation_message(analysis_source);

-- 为 ec_conversation 添加会话结束时间字段
ALTER TABLE ec_conversation
ADD COLUMN IF NOT EXISTS end_time TIMESTAMP;

COMMENT ON COLUMN ec_conversation.end_time IS '会话结束时间';

CREATE INDEX IF NOT EXISTS idx_conversation_end_time
ON ec_conversation(end_time);

CREATE INDEX IF NOT EXISTS idx_conversation_status_time
ON ec_conversation(status, end_time);
