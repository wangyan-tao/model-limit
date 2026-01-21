//package com.starfactory.model.server.schedule;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.starfactory.model.server.config.ModelPoolConfig;
//import com.starfactory.model.server.constants.RedisConstants;
//import com.starfactory.model.server.shared.dto.ModelTokenDto;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.redis.core.RedisTemplate;
//import org.springframework.data.redis.core.script.DefaultRedisScript;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.util.*;
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@Component
//public class TaskBucketJob {
//
//    private final ModelPoolConfig modelPoolConfig;
//    private final RedisTemplate<String, String> redisTemplate;
//    private static final long TIMEOUT_SECONDS = 300;
//    private static final long LOCK_EXPIRE_MILLIS = 90_000;
//    private final ObjectMapper objectMapper;
//
//    private final String instanceId = UUID.randomUUID().toString(); // 当前节点唯一标识
//
//    public TaskBucketJob(RedisTemplate<String, String> redisTemplate,  ModelPoolConfig modelPoolConfig) {
//        this.redisTemplate = redisTemplate;
//        this.modelPoolConfig = modelPoolConfig;
//        this.objectMapper = new ObjectMapper();
//    }
//
//    @Scheduled(fixedDelay = 60_000)
//    public void checkTimeoutTasks() {
//        // 1. 获取分布式锁
//        Boolean locked = redisTemplate.opsForValue().setIfAbsent(
//                jobLockKey(), instanceId, LOCK_EXPIRE_MILLIS, TimeUnit.MILLISECONDS);
//
//        if (Boolean.FALSE.equals(locked)) {
//            log.info("未获取到锁，本节点跳过任务");
//            return;
//        }
//
//        try {
//            log.info("获取到锁，开始执行任务回收检查");
//
//            long now = System.currentTimeMillis() / 1000;
//            long timeoutThreshold = now - TIMEOUT_SECONDS;
//
//            Set<String> timeoutTasks = redisTemplate.opsForZSet()
//                    .rangeByScore(taskBucketKey(), 0, timeoutThreshold);
//
//            if (timeoutTasks == null || timeoutTasks.isEmpty()) {
//                log.info("无超时任务");
//                return;
//            }
//
//            for (String taskJson : timeoutTasks) {
//                ModelTokenDto modelTokenDto = objectMapper.readValue(taskJson, ModelTokenDto.class);
//                if (modelTokenDto == null) {
//                    log.error("超时任务解析失败: {}", taskJson);
//                    continue;
//                }
//                Integer calculateTokenLimitCount = calculateTokenLimitCount(modelTokenDto);
//                boolean success = recoverTokenIfUnderLimit(modelTokenDto, calculateTokenLimitCount);
//                if (success) {
//                    log.warn("超时任务已回收令牌: {}", taskJson);
//                } else {
//                    log.error("超时任务回收失败，失败原因超过最大令牌数无需回收: {}", taskJson);
//                    redisTemplate.opsForZSet().remove(taskBucketKey(), taskJson);
//                }
//            }
//        } catch (Exception e) {
//            log.error("任务回收异常", e);
//        }finally {
//            redisTemplate.delete(jobLockKey());
//            log.info("释放TaskBucketJob锁成功");
//        }
//    }
//
//    /**
//     * 计算该令牌配置最大限制
//     * @param tokenDto
//     * @return
//     */
//    private Integer calculateTokenLimitCount(ModelTokenDto tokenDto) {
//        String url = tokenDto.getUrl();
//
//        Optional<ModelPoolConfig.ModelConfig> first = modelPoolConfig.getModels().stream()
//                .filter(x -> x.getModelName().equals(tokenDto.getModelName())).findFirst();
//        List<ModelPoolConfig.ModelEndpoint> endPointList = first
//                .map(ModelPoolConfig.ModelConfig::getModelEndpoints)
//                .orElse(Collections.emptyList());
//
//        ModelPoolConfig.ModelEndpoint modelEndpoint = endPointList.stream().filter(x -> x.getUrl().equals(url)).findFirst().orElse(null);
//        if (modelEndpoint != null) {
//            return modelEndpoint.getMaxConcurrency() == null ? first.get().getDefaultMaxConcurrency() : modelEndpoint.getMaxConcurrency();
//        }
//        return 0;
//    }
//
//    /**
//     * 回收令牌（前提：该 URL 的令牌未满）
//     *
//     * @param tokenDto       当前要回收的令牌
//     * @param maxConcurrency 当前 URL 最大令牌数（从配置中读取）
//     * @return true 表示成功回收；false 表示未回收（已满或异常）
//     */
//    public boolean recoverTokenIfUnderLimit(ModelTokenDto tokenDto, int maxConcurrency) {
//
//        try {
//            if (maxConcurrency <= 0) {
//                log.warn("当前 URL 最大令牌数小于等于 0，无法回收令牌: {}", tokenDto);
//                return true;
//            }
//            String tokenJson = objectMapper.writeValueAsString(tokenDto);
//            String targetUrl = tokenDto.getUrl();
//
//            String luaScript =
//                    "local setKey = KEYS[1] " +
//                            "local zsetKey = KEYS[2] " +
//                            "local tokenJson = ARGV[1] " +
//                            "local targetUrl = ARGV[2] " +
//                            "local maxConcurrency = tonumber(ARGV[3]) " +
//                            "local items = redis.call('SMEMBERS', setKey) " +
//                            "local count = 0 " +
//                            "for i, item in ipairs(items) do " +
//                            "  local ok, obj = pcall(cjson.decode, item) " +
//                            "  if ok and obj['url'] == targetUrl then " +
//                            "    count = count + 1 " +
//                            "  end " +
//                            "end " +
//                            "if count < maxConcurrency then " +
//                            "  redis.call('SADD', setKey, tokenJson) " +
//                            "  redis.call('ZREM', zsetKey, tokenJson) " +
//                            "  return 1 " +
//                            "else " +
//                            "  return 0 " +
//                            "end";
//
//            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
//            redisScript.setScriptText(luaScript);
//            redisScript.setResultType(Long.class);
//
//            List<String> keys = Arrays.asList(RedisConstants.MODEL_TOKEN_PREFIX + tokenDto.getModelName(), taskBucketKey());
//            List<String> args = Arrays.asList(tokenJson, targetUrl, String.valueOf(maxConcurrency));
//
//            Long result = redisTemplate.execute(redisScript, keys, args.toArray());
//            return result != null && result == 1L;
//
//        } catch (Exception e) {
//            // 日志记录可根据你的 log 框架调整
//            log.error("recoverTokenIfUnderLimit 异常: ", e);
//            return false;
//        }
//    }
//
//    private String taskBucketKey() {
//        return RedisConstants.TASK_BUCKET_KEY;
//    }
//
//    private String jobLockKey() {
//        return RedisConstants.JOB_LOCK_KEY;
//    }
//
//}
//
