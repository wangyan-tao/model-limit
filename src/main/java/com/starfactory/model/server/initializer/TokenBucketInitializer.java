package com.starfactory.model.server.initializer;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.starfactory.model.server.config.ModelPoolConfig;
import com.starfactory.model.server.constants.RedisConstants;
import com.starfactory.model.server.shared.dto.ModelTokenDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenBucketInitializer {

    private final ModelPoolConfig modelPoolConfig;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    @PostConstruct
    public void initOnStartup() {
        initTokenBuckets();
    }
    public void initTokenBuckets() {
        for (ModelPoolConfig.ModelConfig model : modelPoolConfig.getModels()) {
            String modelName = model.getModelName();
            String modelType = model.getModelType();
            Integer defaultConcurrency = model.getDefaultMaxConcurrency();

            List<ModelPoolConfig.ModelEndpoint> endpoints = model.getModelEndpoints();
            if (endpoints == null) continue;

            List<String> tokens = new ArrayList<>();
            for (ModelPoolConfig.ModelEndpoint endpoint : endpoints) {
                int concurrency = endpoint.getMaxConcurrency() != null
                        ? endpoint.getMaxConcurrency()
                        : defaultConcurrency;

                for (int i = 0; i < concurrency; i++) {
                    ModelTokenDto token = new ModelTokenDto();
                    token.setModelName(modelName);
                    token.setModelType(modelType);
                    token.setUrl(endpoint.getUrl());
                    token.setMethod("POST"); // 可以改为配置或枚举
                    token.setUuid(UUID.randomUUID().toString());
                    try {
                        tokens.add(objectMapper.writeValueAsString(token));
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to serialize token", e);
                    }
                }
            }

            // 写入 Redis 的 Set 中
            String redisKey = RedisConstants.MODEL_TOKEN_PREFIX + modelName;
            redisTemplate.delete(redisKey); // 防止重复加载
            if (!tokens.isEmpty()) {
                redisTemplate.opsForSet().add(redisKey, tokens.toArray(new String[0]));
                log.info("初始化完成: " + redisKey + "，共 " + tokens.size() + " 个令牌");
                Set<String> members = redisTemplate.opsForSet().members(redisKey);
                log.info("当前令牌队列: " + JSON.toJSONString(members));
            }
        }
    }
}

