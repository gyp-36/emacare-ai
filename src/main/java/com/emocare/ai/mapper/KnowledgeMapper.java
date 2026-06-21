package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.PsychologyKnowledge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 心理学知识库 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface KnowledgeMapper extends BaseMapper<PsychologyKnowledge> {

    /**
     * 根据类别查询知识列表（明确指定字段）
     */
    @Select("SELECT id, category, title, content, embedding, metadata, " +
            "create_time, update_time, is_deleted " +
            "FROM \"ec_psychology_knowledge\" " +
            "WHERE category = #{category} AND is_deleted = 0")
    java.util.List<PsychologyKnowledge> selectByCategory(@Param("category") Integer category);

    /**
     * 关键词搜索知识（明确指定字段）
     */
    @Select("SELECT id, category, title, content, embedding, metadata, " +
            "create_time, update_time, is_deleted " +
            "FROM \"ec_psychology_knowledge\" " +
            "WHERE (title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR content LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND is_deleted = 0")
    java.util.List<PsychologyKnowledge> searchByKeyword(@Param("keyword") String keyword);
}