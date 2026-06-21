package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话会话 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {

    /**
     * 查询已结束的会话
     */
    @Select("SELECT id, user_id, title, status, emotion_type, risk_level, " +
            "message_count, last_message_time, create_time, update_time, is_deleted " +
            "FROM ec_conversation " +
            "WHERE status = 2 AND is_deleted = 0 " +
            "AND DATE(create_time) = #{date}")
    List<Conversation> selectEndedConversations(@Param("date") LocalDate date);

    /**
     * 查询超时会话（超过指定分钟数无活动）
     */
    @Select("SELECT id, user_id, title, status, emotion_type, risk_level, " +
            "message_count, last_message_time, create_time, update_time, is_deleted " +
            "FROM ec_conversation " +
            "WHERE status = 1 AND is_deleted = 0 " +
            "AND update_time < #{threshold}")
    List<Conversation> selectTimeoutConversations(@Param("threshold") LocalDateTime threshold);

    /**
     * 查询用户的所有会话
     */
    @Select("SELECT id, user_id, title, status, emotion_type, risk_level, " +
            "message_count, last_message_time, create_time, update_time, is_deleted " +
            "FROM ec_conversation " +
            "WHERE user_id = #{userId} AND is_deleted = 0 " +
            "ORDER BY update_time DESC")
    List<Conversation> selectByUserId(@Param("userId") Long userId);
}
