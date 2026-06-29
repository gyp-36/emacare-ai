-- 将 emotion_summary 从 jsonb 改为 text 类型
-- 解决 Java 实体与数据库类型映射问题
ALTER TABLE ec_report ALTER COLUMN emotion_summary TYPE TEXT USING emotion_summary::TEXT;