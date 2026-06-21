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

-- 3. 情绪记录表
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

-- 4. 疏导模板表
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

-- 5. 疏导记录表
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

-- 6. 心理健康报告表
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

-- 7. 心理学知识库表（PGVector）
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

-- 初始化示例数据
INSERT INTO ec_comfort_template (type, emotion_type, risk_level, title, content, tags) VALUES
(1, 'happy', 1, '开心情绪疏导', '很高兴您今天心情不错！继续保持这样的好心情，您可以：\n1. 记录下让您开心的事情\n2. 与朋友分享这份快乐\n3. 做些让自己开心的事', '开心,正面,鼓励'),
(1, 'sad', 2, '悲伤情绪疏导', '我能理解您现在的心情。悲伤是正常的情绪体验，请允许自己感受它。同时建议您：\n1. 找一个安静的地方深呼吸\n2. 听一些舒缓的音乐\n3. 联系信任的朋友聊聊', '悲伤,安慰,支持'),
(1, 'anxious', 3, '焦虑情绪疏导', '我注意到您目前有些焦虑。请先深呼吸，我们可以一起度过这个时刻：\n1. 找一个安全舒适的环境\n2. 进行深呼吸放松练习\n3. 尝试将焦虑写下来\n4. 考虑寻求专业帮助', '焦虑,紧急,专业'),
(1, 'fear', 4, '恐惧危机干预', '【重要提醒】如果您感到无法应对当前的情绪，请立即：\n1. 拨打心理援助热线：400-161-9995\n2. 联系您的紧急联系人\n3. 前往最近的医疗机构\n您不是一个人，有很多人愿意帮助您。', '恐惧,危机,紧急');
