package com.emocare.ai.service.impl;

import com.emocare.ai.service.RedisCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务实现类
 */
@Slf4j
@Service
public class RedisCacheServiceImpl implements RedisCacheService {

    private final StringRedisTemplate redisTemplate;

    public RedisCacheServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== String（字符串）操作 ====================

    @Override
    public void setString(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    @Override
    public void setString(String key, String value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    @Override
    public String getString(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    @Override
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    @Override
    public Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    @Override
    public Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    @Override
    public Boolean setIfAbsent(String key, String value) {
        return redisTemplate.opsForValue().setIfAbsent(key, value);
    }

    @Override
    public Boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit) {
        return redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
    }

    @Override
    public Boolean setIfPresent(String key, String value) {
        return redisTemplate.opsForValue().setIfPresent(key, value);
    }

    // ==================== Hash（哈希）操作 ====================

    @Override
    public void putHash(String key, String hashKey, String value) {
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    @Override
    public void putAllHash(String key, Map<String, String> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    @Override
    public String getHash(String key, String hashKey) {
        Object value = redisTemplate.opsForHash().get(key, hashKey);
        return value != null ? value.toString() : null;
    }

    @Override
    public Map<Object, Object> getAllHash(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    @Override
    public Long deleteHash(String key, String... hashKeys) {
        return redisTemplate.opsForHash().delete(key, (Object[]) hashKeys);
    }

    @Override
    public Boolean hasHashKey(String key, String hashKey) {
        return redisTemplate.opsForHash().hasKey(key, hashKey);
    }

    @Override
    public Long getHashSize(String key) {
        return redisTemplate.opsForHash().size(key);
    }

    // ==================== List（列表）操作 ====================

    @Override
    public Long pushToList(String key, String value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    @Override
    public Long pushToListRight(String key, String value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    @Override
    public Long pushAllToList(String key, String... values) {
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    @Override
    public String popFromList(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    @Override
    public String popFromListRight(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }

    @Override
    public String getFromList(String key, long index) {
        return redisTemplate.opsForList().index(key, index);
    }

    @Override
    public List<String> getListRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    @Override
    public Long getListSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    // ==================== Set（集合）操作 ====================

    @Override
    public Long addToSet(String key, String... values) {
        return redisTemplate.opsForSet().add(key, values);
    }

    @Override
    public Long removeFromSet(String key, String... values) {
        return redisTemplate.opsForSet().remove(key, (Object[]) values);
    }

    @Override
    public Boolean isMemberOfSet(String key, String value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }

    @Override
    public Set<String> getAllSetMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    @Override
    public Long getSetSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    @Override
    public String getRandomSetMember(String key) {
        return redisTemplate.opsForSet().randomMember(key);
    }

    // ==================== Sorted Set（有序集合）操作 ====================

    @Override
    public Boolean addToZSet(String key, String value, double score) {
        return redisTemplate.opsForZSet().add(key, value, score);
    }

    @Override
    public Long addToZSet(String key, Set<ZSetTuple> tuples) {
        Set<ZSetOperations.TypedTuple<String>> typedTuples = new HashSet<>();
        for (ZSetTuple tuple : tuples) {
            typedTuples.add(ZSetOperations.TypedTuple.of(tuple.value(), tuple.score()));
        }
        return redisTemplate.opsForZSet().add(key, typedTuples);
    }

    @Override
    public Long removeFromZSet(String key, String... values) {
        return redisTemplate.opsForZSet().remove(key, (Object[]) values);
    }

    @Override
    public Double incrementZSetScore(String key, String value, double delta) {
        return redisTemplate.opsForZSet().incrementScore(key, value, delta);
    }

    @Override
    public Double getZSetScore(String key, String value) {
        return redisTemplate.opsForZSet().score(key, value);
    }

    @Override
    public Set<String> getZSetRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    @Override
    public Set<ZSetTuple> getZSetRangeWithScores(String key, long start, long end) {
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet().rangeWithScores(key, start, end);
        if (tuples == null) {
            return Collections.emptySet();
        }
        Set<ZSetTuple> result = new LinkedHashSet<>();
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            result.add(new ZSetTuple(tuple.getValue(), tuple.getScore()));
        }
        return result;
    }

    @Override
    public Set<String> getZSetRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    @Override
    public Set<ZSetTuple> getZSetRangeByScoreWithScores(String key, double min, double max) {
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet().rangeByScoreWithScores(key, min, max);
        if (tuples == null) {
            return Collections.emptySet();
        }
        Set<ZSetTuple> result = new LinkedHashSet<>();
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            result.add(new ZSetTuple(tuple.getValue(), tuple.getScore()));
        }
        return result;
    }

    @Override
    public Set<String> getZSetReverseRangeByScore(String key, double max, double min) {
        return redisTemplate.opsForZSet().reverseRangeByScore(key, max, min);
    }

    @Override
    public Long getZSetSize(String key) {
        return redisTemplate.opsForZSet().size(key);
    }

    @Override
    public Long getZSetRank(String key, String value) {
        return redisTemplate.opsForZSet().rank(key, value);
    }

    @Override
    public Long getZSetReverseRank(String key, String value) {
        return redisTemplate.opsForZSet().reverseRank(key, value);
    }

    // ==================== 通用 Key 操作 ====================

    @Override
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    @Override
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    @Override
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    @Override
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    @Override
    public Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }

    @Override
    public Boolean persist(String key) {
        return redisTemplate.persist(key);
    }

    @Override
    public void renameKey(String oldKey, String newKey) {
        redisTemplate.rename(oldKey, newKey);
    }
}
