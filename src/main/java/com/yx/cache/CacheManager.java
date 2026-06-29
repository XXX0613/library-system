package com.yx.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis缓存管理工具类
 * 当Redis不可用时自动降级，所有操作静默返回，不影响业务正常运行
 */
@Slf4j
@Component
public class CacheManager {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private volatile Boolean available = null;

    /**
     * 检测Redis是否可用（带缓存，避免每次操作都尝试连接）
     */
    private boolean isAvailable() {
        if (available != null) {
            return available;
        }
        try {
            redisTemplate.getConnectionFactory().getConnection().ping();
            available = true;
            return true;
        } catch (Exception e) {
            log.warn("Redis 不可用，缓存功能已禁用（启动Redis后可恢复）");
            available = false;
            return false;
        }
    }

    /**
     * 重置可用状态（Redis恢复后重新检测）
     */
    private void resetAvailability() {
        available = null;
    }

    /**
     * 设置缓存（无过期时间）
     */
    public void set(String key, Object value) {
        if (!isAvailable()) return;
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("缓存设置成功: key={}", key);
        } catch (Exception e) {
            log.error("缓存设置失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }

    /**
     * 设置缓存（指定过期时间，单位秒）
     */
    public void set(String key, Object value, long timeout) {
        if (!isAvailable()) return;
        try {
            redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
            log.debug("缓存设置成功: key={}, timeout={}", key, timeout);
        } catch (Exception e) {
            log.error("缓存设置失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }

    /**
     * 获取缓存
     */
    public Object get(String key) {
        if (!isAvailable()) return null;
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("缓存获取失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
            return null;
        }
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        if (!isAvailable()) return;
        try {
            redisTemplate.delete(key);
            log.debug("缓存删除成功: key={}", key);
        } catch (Exception e) {
            log.error("缓存删除失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }

    /**
     * 批量删除缓存
     */
    public void deletePattern(String pattern) {
        if (!isAvailable()) return;
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            log.debug("批量删除缓存成功: pattern={}", pattern);
        } catch (Exception e) {
            log.error("批量删除缓存失败: pattern={}", pattern, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }

    /**
     * 检查缓存是否存在
     */
    public boolean hasKey(String key) {
        if (!isAvailable()) return false;
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("检查缓存失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
            return false;
        }
    }

    /**
     * 获取缓存过期时间（秒）
     */
    public long getExpire(String key) {
        if (!isAvailable()) return -1;
        try {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.error("获取过期时间失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
            return -1;
        }
    }

    /**
     * 设置缓存过期时间
     */
    public void expire(String key, long timeout) {
        if (!isAvailable()) return;
        try {
            redisTemplate.expire(key, timeout, TimeUnit.SECONDS);
            log.debug("设置过期时间成功: key={}, timeout={}", key, timeout);
        } catch (Exception e) {
            log.error("设置过期时间失败: key={}", key, e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }

    /**
     * 清空所有缓存
     */
    public void flushAll() {
        if (!isAvailable()) return;
        try {
            redisTemplate.getConnectionFactory().getConnection().flushAll();
            log.info("清空所有缓存成功");
        } catch (Exception e) {
            log.error("清空缓存失败", e);
            if (e instanceof RedisConnectionFailureException) resetAvailability();
        }
    }
}
