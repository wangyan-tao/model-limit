package com.starfactory.model.server.utils;

import lombok.experimental.UtilityClass;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * Lua脚本工具类
 * 提供令牌桶操作相关的Lua脚本
 */
@UtilityClass
public class LuaScriptUtil {

    /**
     * 获取令牌脚本：从令牌桶中弹出令牌并添加到临时队列
     * KEYS[1]: token_bucket_key
     * KEYS[2]: temp_task_queue_key
     * ARGV[1]: current_timestamp
     * 
     * @return Redis脚本对象
     */
    public DefaultRedisScript<String> getAcquireTokenScript() {
        String luaScript =
                "local token = redis.call('SPOP', KEYS[1]) " +
                "if token then " +
                "  redis.call('ZADD', KEYS[2], ARGV[1], token) " +
                "  return token " +
                "else " +
                "  return nil " +
                "end";

        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(String.class);
        return script;
    }

    /**
     * 释放令牌脚本：从临时队列中移除令牌并返回到令牌桶
     * KEYS[1]: temp_task_queue_key
     * KEYS[2]: token_bucket_key
     * ARGV[1]: token_string
     * 
     * @return Redis脚本对象
     */
    public DefaultRedisScript<Long> getReleaseTokenScript() {
        String luaScript =
                "local removed = redis.call('ZREM', KEYS[1], ARGV[1]) " +
                "if removed > 0 then " +
                "  redis.call('SADD', KEYS[2], ARGV[1]) " +
                "  return 1 " +
                "else " +
                "  return 0 " +
                "end";

        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(Long.class);
        return script;
    }

    /**
     * 超时处理脚本：处理超时令牌
     * KEYS[1]: temp_task_queue_key
     * KEYS[2]: token_bucket_key
     * ARGV[1]: token_string
     * 
     * @return Redis脚本对象
     */
    public DefaultRedisScript<Long> getTimeoutHandlingScript() {
        // 目前与释放令牌脚本相同，但保留扩展性
        String luaScript =
                "local removed = redis.call('ZREM', KEYS[1], ARGV[1]) " +
                "if removed > 0 then " +
                "  redis.call('SADD', KEYS[2], ARGV[1]) " +
                "  return 1 " +
                "else " +
                "  return 0 " +
                "end";

        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(Long.class);
        return script;
    }

    /**
     * 批量超时处理脚本：处理所有超时的令牌
     * KEYS[1]: temp_task_queue_key
     * KEYS[2]: token_bucket_key
     * ARGV[1]: timeout_threshold (timestamp)
     * 
     * @return Redis脚本对象
     */
    public DefaultRedisScript<Long> getBatchTimeoutHandlingScript() {
        String luaScript =
                "local timeoutTokens = redis.call('ZRANGEBYSCORE', KEYS[1], 0, ARGV[1]) " +
                "local count = 0 " +
                "for i, token in ipairs(timeoutTokens) do " +
                "  redis.call('ZREM', KEYS[1], token) " +
                "  redis.call('SADD', KEYS[2], token) " +
                "  count = count + 1 " +
                "end " +
                "return count";

        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(luaScript);
        script.setResultType(Long.class);
        return script;
    }
} 