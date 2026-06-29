package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.ConversationMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 对话消息 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface ConversationMessageMapper extends BaseMapper<ConversationMessage> {

    /**
     * 查询会话的所有消息
     */
    @Select("SELECT id, conversation_id, user_id, role, content_type, text_content, " +
            "emotion_type, emotion_confidence, risk_level, analysis_source, " +
            "create_time, is_deleted " +
            "FROM ec_conversation_message " +
            "WHERE conversation_id = #{conversationId} AND is_deleted = 0 " +
            "ORDER BY create_time ASC")
    List<ConversationMessage> selectByConversationId(@Param("conversationId") Long conversationId);

    /**
     * 查询用户在指定时间范围内的消息
     */
    @Select("SELECT id, conversation_id, user_id, role, content_type, text_content, " +
            "emotion_type, emotion_confidence, risk_level, analysis_source, " +
            "create_time, is_deleted " +
            "FROM ec_conversation_message " +
            "WHERE user_id = #{userId} AND is_deleted = 0 " +
            "AND create_time >= #{startTime} AND create_time <= #{endTime} " +
            "ORDER BY create_time ASC")
    List<ConversationMessage> selectByUserIdAndTimeRange(
        @Param("userId") Long userId,
        @Param("startTime") java.time.LocalDateTime startTime,
        @Param("endTime") java.time.LocalDateTime endTime
    );

    /**
     * 查询用户在指定会话和时间范围内的消息
     */
    @Select("SELECT id, conversation_id, user_id, role, content_type, text_content, " +
            "emotion_type, emotion_confidence, risk_level, analysis_source, " +
            "create_time, is_deleted " +
            "FROM ec_conversation_message " +
            "WHERE user_id = #{userId} AND conversation_id = #{conversationId} " +
            "AND is_deleted = 0 AND create_time >= #{startTime} AND create_time <= #{endTime} " +
            "ORDER BY create_time ASC")
    List<ConversationMessage> selectByUserIdAndConversationIdAndTimeRange(
        @Param("userId") Long userId,
        @Param("conversationId") Long conversationId,
        @Param("startTime") java.time.LocalDateTime startTime,
        @Param("endTime") java.time.LocalDateTime endTime
    );

    /**
     * 查询会话最近 N 条消息(按 create_time DESC, 取前 N)
     */
    @Select("SELECT id, conversation_id, user_id, role, content_type, text_content, " +
            "emotion_type, emotion_confidence, risk_level, analysis_source, " +
            "create_time, is_deleted " +
            "FROM ec_conversation_message " +
            "WHERE conversation_id = #{conversationId} AND is_deleted = 0 " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<ConversationMessage> selectRecent(@Param("conversationId") Long conversationId,
                                            @Param("limit") int limit);
}
