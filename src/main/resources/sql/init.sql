-- =====================================================
-- EmoCare AI 数据库初始化脚本
-- 规范：禁止外键，使用 TINYINT 枚举
-- =====================================================

-- 1. 用户表
CREATE TABLE IF NOT EXISTS "ec_user" (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    emergency_contact VARCHAR(100),
    emergency_phone VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_user_username ON "ec_user"(username);

COMMENT ON COLUMN "ec_user".id IS '用户ID，主键自增';
COMMENT ON COLUMN "ec_user".username IS '用户名，唯一';
COMMENT ON COLUMN "ec_user".password IS '密码（加密存储）';
COMMENT ON COLUMN "ec_user".email IS '邮箱';
COMMENT ON COLUMN "ec_user".phone IS '手机号';
COMMENT ON COLUMN "ec_user".emergency_contact IS '紧急联系人姓名';
COMMENT ON COLUMN "ec_user".emergency_phone IS '紧急联系人电话';
COMMENT ON COLUMN "ec_user".create_time IS '创建时间';
COMMENT ON COLUMN "ec_user".update_time IS '更新时间';
COMMENT ON COLUMN "ec_user".is_deleted IS '删除标志：0=未删除，1=已删除';

-- 2. 用户会话表
CREATE TABLE IF NOT EXISTS ec_user_session (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    refresh_token VARCHAR(500),
    expires_at TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_user_session_user_id ON ec_user_session(user_id);
CREATE INDEX IF NOT EXISTS idx_ec_user_session_token ON ec_user_session(token);

COMMENT ON COLUMN ec_user_session.id IS '会话ID，主键自增';
COMMENT ON COLUMN ec_user_session.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_user_session.token IS '访问令牌';
COMMENT ON COLUMN ec_user_session.refresh_token IS '刷新令牌';
COMMENT ON COLUMN ec_user_session.expires_at IS '令牌过期时间';
COMMENT ON COLUMN ec_user_session.create_time IS '创建时间';
COMMENT ON COLUMN ec_user_session.update_time IS '更新时间';
COMMENT ON COLUMN ec_user_session.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 3. 对话会话表
CREATE TABLE IF NOT EXISTS ec_conversation (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    status SMALLINT DEFAULT 1,
    emotion_type VARCHAR(50),
    risk_level SMALLINT,
    message_count INT DEFAULT 0,
    last_message_time TIMESTAMP,
    end_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_user_id ON ec_conversation(user_id);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_user_status ON ec_conversation(user_id, status);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_create_time ON ec_conversation(create_time DESC);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_end_time ON ec_conversation(end_time);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_status_time ON ec_conversation(status, end_time);

COMMENT ON COLUMN ec_conversation.id IS '会话ID，主键自增';
COMMENT ON COLUMN ec_conversation.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_conversation.title IS '会话标题';
COMMENT ON COLUMN ec_conversation.status IS '会话状态：1=进行中，0=已结束';
COMMENT ON COLUMN ec_conversation.emotion_type IS '情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_conversation.risk_level IS '风险等级：1=低风险，2=中风险，3=高风险，4=极高风险';
COMMENT ON COLUMN ec_conversation.message_count IS '消息数量';
COMMENT ON COLUMN ec_conversation.last_message_time IS '最后消息时间';
COMMENT ON COLUMN ec_conversation.end_time IS '会话结束时间';
COMMENT ON COLUMN ec_conversation.create_time IS '创建时间';
COMMENT ON COLUMN ec_conversation.update_time IS '更新时间';
COMMENT ON COLUMN ec_conversation.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 4. 对话消息表
CREATE TABLE IF NOT EXISTS ec_conversation_message (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role SMALLINT NOT NULL,
    content_type SMALLINT NOT NULL,
    text_content TEXT,
    emotion_type VARCHAR(50),
    emotion_confidence DECIMAL(5,4),
    risk_level SMALLINT,
    analysis_source VARCHAR(20) DEFAULT 'AI',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_message_conv_id ON ec_conversation_message(conversation_id);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_message_user_id ON ec_conversation_message(user_id);
CREATE INDEX IF NOT EXISTS idx_ec_conversation_message_create_time ON ec_conversation_message(create_time ASC);
CREATE INDEX IF NOT EXISTS idx_conversation_message_analysis_source ON ec_conversation_message(analysis_source);

COMMENT ON COLUMN ec_conversation_message.id IS '消息ID，主键自增';
COMMENT ON COLUMN ec_conversation_message.conversation_id IS '会话ID，关联ec_conversation表';
COMMENT ON COLUMN ec_conversation_message.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_conversation_message.role IS '消息角色：1=用户，2=AI助手';
COMMENT ON COLUMN ec_conversation_message.content_type IS '内容类型：1=文本，2=语音，3=图片，4=视频';
COMMENT ON COLUMN ec_conversation_message.text_content IS '文本内容';
COMMENT ON COLUMN ec_conversation_message.emotion_type IS '情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_conversation_message.emotion_confidence IS '情绪置信度（0.0000-1.0000）';
COMMENT ON COLUMN ec_conversation_message.risk_level IS '风险等级：1=低风险，2=中风险，3=高风险，4=极高风险';
COMMENT ON COLUMN ec_conversation_message.analysis_source IS '分析来源：KNOWLEDGE=知识库，AI=AI分析';
COMMENT ON COLUMN ec_conversation_message.create_time IS '创建时间';
COMMENT ON COLUMN ec_conversation_message.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 6. 情绪记录表
CREATE TABLE IF NOT EXISTS ec_emotion_record (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    input_type SMALLINT NOT NULL,
    input_content TEXT,
    text_emotion VARCHAR(50),
    text_confidence DECIMAL(5,4),
    voice_emotion VARCHAR(50),
    voice_confidence DECIMAL(5,4),
    face_emotion VARCHAR(50),
    face_confidence DECIMAL(5,4),
    fused_emotion VARCHAR(50),
    risk_level SMALLINT NOT NULL,
    risk_score DECIMAL(5,2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_emotion_record_user_id ON ec_emotion_record(user_id);
CREATE INDEX IF NOT EXISTS idx_ec_emotion_record_user_created ON ec_emotion_record(user_id, create_time);

COMMENT ON COLUMN ec_emotion_record.id IS '记录ID，主键自增';
COMMENT ON COLUMN ec_emotion_record.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_emotion_record.input_type IS '输入类型：1=文本，2=语音，3=面部';
COMMENT ON COLUMN ec_emotion_record.input_content IS '输入内容';
COMMENT ON COLUMN ec_emotion_record.text_emotion IS '文本情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_emotion_record.text_confidence IS '文本情绪置信度（0.0000-1.0000）';
COMMENT ON COLUMN ec_emotion_record.voice_emotion IS '语音情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_emotion_record.voice_confidence IS '语音情绪置信度（0.0000-1.0000）';
COMMENT ON COLUMN ec_emotion_record.face_emotion IS '面部情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_emotion_record.face_confidence IS '面部情绪置信度（0.0000-1.0000）';
COMMENT ON COLUMN ec_emotion_record.fused_emotion IS '融合情绪类型（综合文本、语音、面部识别的最终情绪判断）';
COMMENT ON COLUMN ec_emotion_record.risk_level IS '风险等级：1=低风险，2=中风险，3=高风险，4=极高风险';
COMMENT ON COLUMN ec_emotion_record.risk_score IS '风险分数（0.00-100.00）';
COMMENT ON COLUMN ec_emotion_record.create_time IS '创建时间';
COMMENT ON COLUMN ec_emotion_record.update_time IS '更新时间';
COMMENT ON COLUMN ec_emotion_record.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 7. 疏导模板表
CREATE TABLE IF NOT EXISTS ec_comfort_template (
    id BIGSERIAL PRIMARY KEY,
    type SMALLINT NOT NULL,
    emotion_type VARCHAR(50) NOT NULL,
    risk_level SMALLINT NOT NULL,
    title VARCHAR(200),
    content TEXT NOT NULL,
    tags VARCHAR(500),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_comfort_template_emotion_risk ON ec_comfort_template(emotion_type, risk_level);

COMMENT ON COLUMN ec_comfort_template.id IS '模板ID，主键自增';
COMMENT ON COLUMN ec_comfort_template.type IS '模板类型：1=疏导模板，2=危机干预模板';
COMMENT ON COLUMN ec_comfort_template.emotion_type IS '情绪类型：happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性';
COMMENT ON COLUMN ec_comfort_template.risk_level IS '风险等级：1=低风险，2=中风险，3=高风险，4=极高风险';
COMMENT ON COLUMN ec_comfort_template.title IS '模板标题';
COMMENT ON COLUMN ec_comfort_template.content IS '模板内容';
COMMENT ON COLUMN ec_comfort_template.tags IS '标签，多个标签用逗号分隔';
COMMENT ON COLUMN ec_comfort_template.create_time IS '创建时间';
COMMENT ON COLUMN ec_comfort_template.update_time IS '更新时间';
COMMENT ON COLUMN ec_comfort_template.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 8. 疏导记录表
CREATE TABLE IF NOT EXISTS ec_comfort_record (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    record_id BIGINT NOT NULL,
    content TEXT,
    type SMALLINT NOT NULL,
    feedback TEXT,
    rating SMALLINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_comfort_record_record_id ON ec_comfort_record(record_id);
CREATE INDEX IF NOT EXISTS idx_ec_comfort_record_user_id ON ec_comfort_record(user_id);

COMMENT ON COLUMN ec_comfort_record.id IS '记录ID，主键自增';
COMMENT ON COLUMN ec_comfort_record.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_comfort_record.record_id IS '原记录ID，关联ec_emotion_record表';
COMMENT ON COLUMN ec_comfort_record.content IS '疏导内容';
COMMENT ON COLUMN ec_comfort_record.type IS '疏导类型：1=文本疏导，2=语音疏导，3=混合疏导';
COMMENT ON COLUMN ec_comfort_record.feedback IS '用户反馈';
COMMENT ON COLUMN ec_comfort_record.rating IS '评分：1=非常不满意，2=不满意，3=一般，4=满意，5=非常满意';
COMMENT ON COLUMN ec_comfort_record.create_time IS '创建时间';
COMMENT ON COLUMN ec_comfort_record.update_time IS '更新时间';
COMMENT ON COLUMN ec_comfort_record.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 9. 心理健康报告表
CREATE TABLE IF NOT EXISTS ec_report (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type SMALLINT NOT NULL,
    period_start DATE,
    period_end DATE,
    emotion_summary JSONB,
    trend_analysis TEXT,
    advice TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_report_user_type ON ec_report(user_id, type);

COMMENT ON COLUMN ec_report.id IS '报告ID，主键自增';
COMMENT ON COLUMN ec_report.user_id IS '用户ID，关联ec_user表';
COMMENT ON COLUMN ec_report.type IS '报告类型：1=日报，2=周报，3=月报，4=年度报告';
COMMENT ON COLUMN ec_report.period_start IS '统计周期开始日期';
COMMENT ON COLUMN ec_report.period_end IS '统计周期结束日期';
COMMENT ON COLUMN ec_report.emotion_summary IS '情绪摘要（JSON格式，包含各情绪类型的时间分布、占比等）';
COMMENT ON COLUMN ec_report.trend_analysis IS '趋势分析（AI生成的文本分析）';
COMMENT ON COLUMN ec_report.advice IS '建议（AI生成的个性化建议）';
COMMENT ON COLUMN ec_report.create_time IS '创建时间';
COMMENT ON COLUMN ec_report.update_time IS '更新时间';
COMMENT ON COLUMN ec_report.is_deleted IS '删除标志：0=未删除，1=已删除';

-- 10. 心理学知识库表（PGVector）
CREATE TABLE IF NOT EXISTS ec_psychology_knowledge (
    id BIGSERIAL PRIMARY KEY,
    category SMALLINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    embedding VECTOR(1536),
    metadata JSONB,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);
CREATE INDEX IF NOT EXISTS idx_ec_psychology_knowledge_category ON ec_psychology_knowledge(category);

COMMENT ON COLUMN ec_psychology_knowledge.id IS '知识ID，主键自增';
COMMENT ON COLUMN ec_psychology_knowledge.category IS '知识类别：1=情绪管理，2=压力应对，3=人际关系，4=自我成长，5=睡眠管理，6=危机干预';
COMMENT ON COLUMN ec_psychology_knowledge.title IS '知识标题';
COMMENT ON COLUMN ec_psychology_knowledge.content IS '知识内容（正文）';
COMMENT ON COLUMN ec_psychology_knowledge.embedding IS '向量嵌入（用于语义检索，1536维）';
COMMENT ON COLUMN ec_psychology_knowledge.metadata IS '元数据（包含来源、标签、适用场景等信息）';
COMMENT ON COLUMN ec_psychology_knowledge.create_time IS '创建时间';
COMMENT ON COLUMN ec_psychology_knowledge.update_time IS '更新时间';
COMMENT ON COLUMN ec_psychology_knowledge.is_deleted IS '删除标志：0=未删除，1=已删除';

-- =====================================================
-- 枚举值汇总
-- =====================================================
-- is_deleted: 0=未删除，1=已删除
-- status: 1=进行中，0=已结束
-- role: 1=用户，2=AI助手
-- content_type: 1=文本，2=语音，3=图片，4=视频
-- input_type: 1=文本，2=语音，3=面部
-- risk_level: 1=低风险，2=中风险，3=高风险，4=极高风险
-- emotion_type: happy=开心，sad=悲伤，anxious=焦虑，fear=恐惧，angry=愤怒，neutral=中性
-- analysis_source: KNOWLEDGE=知识库，AI=AI分析
-- type(模板): 1=疏导模板，2=危机干预模板
-- type(疏导记录): 1=文本疏导，2=语音疏导，3=混合疏导
-- type(报告): 1=日报，2=周报，3=月报，4=年度报告
-- rating: 1=非常不满意，2=不满意，3=一般，4=满意，5=非常满意
-- category: 1=情绪管理，2=压力应对，3=人际关系，4=自我成长，5=睡眠管理，6=危机干预

-- 初始化示例数据
INSERT INTO ec_comfort_template (type, emotion_type, risk_level, title, content, tags) VALUES
(1, 'happy', 1, '开心情绪疏导', '很高兴您今天心情不错！继续保持这样的好心情，您可以：\n1. 记录下让您开心的事情\n2. 与朋友分享这份快乐\n3. 做些让自己开心的事', '开心,正面,鼓励'),
(1, 'sad', 2, '悲伤情绪疏导', '我能理解您现在的心情。悲伤是正常的情绪体验，请允许自己感受它。同时建议您：\n1. 找一个安静的地方深呼吸\n2. 听一些舒缓的音乐\n3. 联系信任的朋友聊聊', '悲伤,安慰,支持'),
(1, 'anxious', 3, '焦虑情绪疏导', '我注意到您目前有些焦虑。请先深呼吸，我们可以一起度过这个时刻：\n1. 找一个安全舒适的环境\n2. 进行深呼吸放松练习\n3. 尝试将焦虑写下来\n4. 考虑寻求专业帮助', '焦虑,紧急,专业'),
(1, 'fear', 4, '恐惧危机干预', '【重要提醒】如果您感到无法应对当前的情绪，请立即：\n1. 拨打心理援助热线：400-161-9995\n2. 联系您的紧急联系人\n3. 前往最近的医疗机构\n您不是一个人，有很多人愿意帮助您。', '恐惧,危机,紧急');
