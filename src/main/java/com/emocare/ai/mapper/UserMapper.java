package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户（明确指定字段）
     */
    @Select("SELECT id, username, password, email, phone, " +
            "emergency_contact, emergency_phone, create_time, update_time " +
            "FROM \"ec_user\" WHERE username = #{username} AND is_deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 检查用户名是否存在（只查询计数字段）
     */
    @Select("SELECT COUNT(1) FROM \"ec_user\" WHERE username = #{username} AND is_deleted = 0")
    boolean existsByUsername(@Param("username") String username);
}