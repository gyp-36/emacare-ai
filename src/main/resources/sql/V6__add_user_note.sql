-- 用户笔记表
CREATE TABLE ec_user_note (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    emotion_type VARCHAR(50),
    emotion_confidence DECIMAL(5,4),
    risk_level SMALLINT,
    analysis_result TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT DEFAULT 0
);

CREATE INDEX idx_ec_user_note_user_id ON ec_user_note(user_id);
CREATE INDEX idx_ec_user_note_create_time ON ec_user_note(create_time DESC);
