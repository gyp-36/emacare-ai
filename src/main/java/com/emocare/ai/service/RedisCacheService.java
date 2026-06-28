package com.emocare.ai.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务接口
 * 提供 Redis 五大数据结构的完整操作
 */
public interface RedisCacheService {

    // ==================== String（字符串）操作 ====================

    /**
     * 设置字符串值
     */
    void setString(String key, String value);

    /**
     * 设置字符串值，带过期时间
     */
    void setString(String key, String value, long timeout, TimeUnit unit);

    /**
     * 获取字符串值
     */
    String getString(String key);

    /**
     * 递增（+1）
     */
    Long increment(String key);

    /**
     * 递增指定值
     */
    Long increment(String key, long delta);

    /**
     * 递减（-1）
     */
    Long decrement(String key);

    /**
     * 递减指定值
     */
    Long decrement(String key, long delta);

    /**
     * SETNX - 不存在则设置
     */
    Boolean setIfAbsent(String key, String value);

    /**
     * SETNX - 不存在则设置，带过期时间
     */
    Boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit);

    /**
     * SETX - 存在则设置
     */
    Boolean setIfPresent(String key, String value);

    // ==================== Hash（哈希）操作 ====================

    /**
     * 设置哈希字段
     */
    void putHash(String key, String hashKey, String value);

    /**
     * 批量设置哈希
     */
    void putAllHash(String key, Map<String, String> map);

    /**
     * 获取哈希字段值
     */
    String getHash(String key, String hashKey);

    /**
     * 获取所有哈希字段
     */
    Map<Object, Object> getAllHash(String key);

    /**
     * 删除哈希字段
     */
    Long deleteHash(String key, String... hashKeys);

    /**
     * 判断哈希字段是否存在
     */
    Boolean hasHashKey(String key, String hashKey);

    /**
     * 获取哈希字段数量
     */
    Long getHashSize(String key);

    // ==================== List（列表）操作 ====================

    /**
     * 从左侧 push（LPUSH）
     */
    Long pushToList(String key, String value);

    /**
     * 从右侧 push（RPUSH）
     */
    Long pushToListRight(String key, String value);

    /**
     * 批量 push
     */
    Long pushAllToList(String key, String... values);

    /**
     * 从左侧 pop（LPOP）
     */
    String popFromList(String key);

    /**
     * 从右侧 pop（RPOP）
     */
    String popFromListRight(String key);

    /**
     * 按索引获取元素
     */
    String getFromList(String key, long index);

    /**
     * 范围获取（LRANGE）
     */
    List<String> getListRange(String key, long start, long end);

    /**
     * 获取列表长度
     */
    Long getListSize(String key);

    // ==================== Set（集合）操作 ====================

    /**
     * 添加到集合
     */
    Long addToSet(String key, String... values);

    /**
     * 从集合移除
     */
    Long removeFromSet(String key, String... values);

    /**
     * 判断是否为集合成员
     */
    Boolean isMemberOfSet(String key, String value);

    /**
     * 获取所有集合成员
     */
    Set<String> getAllSetMembers(String key);

    /**
     * 获取集合大小
     */
    Long getSetSize(String key);

    /**
     * 随机获取一个成员
     */
    String getRandomSetMember(String key);

    // ==================== Sorted Set（有序集合）操作 ====================

    /**
     * 添加到有序集合
     */
    Boolean addToZSet(String key, String value, double score);

    /**
     * 批量添加到有序集合
     */
    Long addToZSet(String key, Set<ZSetTuple> tuples);

    /**
     * 从有序集合移除
     */
    Long removeFromZSet(String key, String... values);

    /**
     * 增加成员分数
     */
    Double incrementZSetScore(String key, String value, double delta);

    /**
     * 获取成员分数
     */
    Double getZSetScore(String key, String value);

    /**
     * 按索引范围获取（从小到大）
     */
    Set<String> getZSetRange(String key, long start, long end);

    /**
     * 按索引范围获取（带分数，从小到大）
     */
    Set<ZSetTuple> getZSetRangeWithScores(String key, long start, long end);

    /**
     * 按分数范围获取
     */
    Set<String> getZSetRangeByScore(String key, double min, double max);

    /**
     * 按分数范围获取（带分数）
     */
    Set<ZSetTuple> getZSetRangeByScoreWithScores(String key, double min, double max);

    /**
     * 按分数倒序获取
     */
    Set<String> getZSetReverseRangeByScore(String key, double max, double min);

    /**
     * 获取有序集合大小
     */
    Long getZSetSize(String key);

    /**
     * 获取成员排名（从小到大，0开始）
     */
    Long getZSetRank(String key, String value);

    /**
     * 获取成员排名（从大到小，0开始）
     */
    Long getZSetReverseRank(String key, String value);

    // ==================== 通用 Key 操作 ====================

    /**
     * 删除 key
     */
    Boolean delete(String key);

    /**
     * 判断 key 是否存在
     */
    Boolean hasKey(String key);

    /**
     * 设置过期时间
     */
    Boolean expire(String key, long timeout, TimeUnit unit);

    /**
     * 获取剩余过期时间（秒）
     */
    Long getExpire(String key);

    /**
     * 获取剩余过期时间（指定单位）
     */
    Long getExpire(String key, TimeUnit unit);

    /**
     * 移除过期时间（永久保存）
     */
    Boolean persist(String key);

    /**
     * 重命名 key
     */
    void renameKey(String oldKey, String newKey);

    // ==================== 辅助类 ====================

    /**
     * 有序集合成员元组
     */
    record ZSetTuple(String value, Double score) {
    }
}
