package com.starfactory.model.server.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 **/
@Component
@Slf4j
public class RedisUtil {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 存入Redis值
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, String value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 存入Redis值，并设置过期时间
     *
     * @param key        键
     * @param value      值
     * @param expireTime 过期时间（秒）
     */
    public void set(String key, String value, Long expireTime) {
        redisTemplate.opsForValue().set(key, value, expireTime, TimeUnit.SECONDS);
    }

    public Boolean setNx(String key, String value) {
        return redisTemplate.opsForValue().setIfAbsent(key, value);
    }


    /**
     * 设置超时时间
     *
     * @param key     键
     * @param seconds 超时时间
     * @return
     */
    public Boolean expire(String key, Long seconds) {
        return redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }
    /**
     * 设置超时时间
     *
     * @param key     键
     * @param time 超时时间
     * @param timeUnit
     * @return
     */
    public Boolean expire(String key, Long time, TimeUnit timeUnit) {
        return redisTemplate.expire(key, time, timeUnit);
    }


    /**
     * 获取值
     *
     * @param key 键
     * @return
     */
    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除Redis中指定key
     *
     * @param key 要删除的key
     */
    public void del(String key) {
        redisTemplate.delete(key);
    }

    public Long increment(String key,  Long l) {
        return redisTemplate.opsForValue().increment(key, l);
    }
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }
}
