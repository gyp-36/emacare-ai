package com.emocare.ai.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.*;
import java.util.Map;

/**
 * PostgreSQL jsonb 类型处理器
 * 支持 Map 和 String 类型，写入时序列化为 JSON 字符串，读取时反序列化为 Map
 */
@MappedTypes({Map.class, String.class})
public class PgJsonbTypeHandler extends BaseTypeHandler<Object> {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object parameter, JdbcType jdbcType) throws SQLException {
        try {
            String json;
            if (parameter instanceof String) {
                json = (String) parameter;
            } else {
                json = OBJECT_MAPPER.writeValueAsString(parameter);
            }
            // 使用 Types.OTHER 让 PostgreSQL 将其识别为 jsonb
            ps.setObject(i, json, Types.OTHER);
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to serialize to JSON", e);
        }
    }

    @Override
    public Object getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        if (json == null || json.isEmpty()) {
            Object obj = rs.getObject(columnName);
            if (obj != null) {
                json = obj.toString();
            }
        }
        return parseJson(json);
    }

    @Override
    public Object getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        if (json == null || json.isEmpty()) {
            Object obj = rs.getObject(columnIndex);
            if (obj != null) {
                json = obj.toString();
            }
        }
        return parseJson(json);
    }

    @Override
    public Object getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        if (json == null || json.isEmpty()) {
            Object obj = cs.getObject(columnIndex);
            if (obj != null) {
                json = obj.toString();
            }
        }
        return parseJson(json);
    }

    private Map<String, Object> parseJson(String json) throws SQLException {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            throw new SQLException("Failed to parse JSON to Map", e);
        }
    }
}