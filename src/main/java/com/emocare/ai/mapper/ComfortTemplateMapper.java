package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.ComfortTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 疏导模板 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface ComfortTemplateMapper extends BaseMapper<ComfortTemplate> {

    /**
     * 查询疏导模板（明确指定字段）
     */
    @Select("SELECT id, type, emotion_type, risk_level, title, content, tags, " +
            "create_time, update_time, is_deleted " +
            "FROM \"ec_comfort_template\" " +
            "WHERE type = #{type} AND emotion_type = #{emotionType} " +
            "AND risk_level = #{riskLevel} AND is_deleted = 0 " +
            "ORDER BY RANDOM() LIMIT 1")
    ComfortTemplate selectTemplate(@Param("type") Integer type,
                                   @Param("emotionType") String emotionType,
                                   @Param("riskLevel") Integer riskLevel);
}