error id: file:///D:/project/chinatele/model-limit/src/main/java/com/starfactory/model/server/service/impl/ModelProxyServiceImpl.java:_empty_/ModelProxyRequest#
file:///D:/project/chinatele/model-limit/src/main/java/com/starfactory/model/server/service/impl/ModelProxyServiceImpl.java
empty definition using pc, found symbol in pc: _empty_/ModelProxyRequest#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 2002
uri: file:///D:/project/chinatele/model-limit/src/main/java/com/starfactory/model/server/service/impl/ModelProxyServiceImpl.java
text:
```scala
package com.starfactory.model.server.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starfactory.model.server.common.enums.ResponseEnum;
import com.starfactory.model.server.common.model.response.ResponseInfo;
import com.starfactory.model.server.api.ModelApiClientFactory;
import com.starfactory.model.server.config.ModelPoolConfig;
import com.starfactory.model.server.constants.RedisConstants;
import com.starfactory.model.server.shared.request.ModelProxyRequest;
import com.starfactory.model.server.service.ModelProxyService;
import com.starfactory.model.server.shared.dto.ModelTokenDto;
import com.starfactory.model.server.utils.LuaScriptUtil;
import com.starfactory.model.server.api.ModelApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import retrofit2.Call;
import retrofit2.Response;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 模型代理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelProxyServiceImpl implements ModelProxyService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    @Resource
    private ModelApiClientFactory modelApiClientFactory;

    // 令牌超时时间（秒）
    private static final long TOKEN_TIMEOUT = 300;
    
    // 模型请求超时时间（毫秒）
    private static final long MODEL_REQUEST_TIMEOUT = 60000;

    @Autowired
    private ModelPoolConfig modelPoolConfig;

    /**
     * 处理模型代理请求，使用RetrofitClient实现
     *
     * @param request 代理请求
     * @return 代理响应
     */
    @Override
    public ResponseInfo processRequest(ModelP@@roxyRequest request) {
        log.info("processRequest request modelName={}, targetUri={}", request.getModelName(), request.getTargetUri());
        
        // 从对应模型的令牌桶获取令牌
        ModelTokenDto token = this.acquireModelToken(request.getModelName());
        log.info("processRequest token{}", token);

        // 如果没有可用令牌，返回错误
        if (token == null) {
            log.info("processRequest token is empty {}", request.getModelName());
            return ResponseInfo.fail(ResponseEnum.MODEL_TOKEN_EMPTY.getCode(), "模型令牌桶为空");
        }

        // TODO 模型调用根据用户输入判断是否超过token限制
        
        try {
            // 从令牌中获取模型服务URL
            String modelUrl = token.getUrl();
            log.info("processRequest modelUrl: {}", modelUrl);

            // 处理URL路径拼接
            String targetUri = request.getTargetUri();
            if (targetUri.startsWith("/") && modelUrl.endsWith("/")) {
                targetUri = targetUri.substring(1);
            } else if (!targetUri.startsWith("/") && !modelUrl.endsWith("/")) {
                targetUri = "/" + targetUri;
            }
            log.info("processRequest targetUri: {}", targetUri);

            // 记录开始时间
            long startTime = System.currentTimeMillis();

            // 根据请求方法调用不同的接口
            ModelApiClient client = modelApiClientFactory.createClient(modelUrl);
            String method = request.getMethod().toUpperCase();
            Call<ResponseBody> call;
            
            Map<String, String> headers = request.getHeader();
            // 如果没有提供请求头，则使用无请求头的API
            if (headers == null || headers.isEmpty()) {
                switch (method) {
                    case "GET":
                        call = client.get(targetUri);
                        break;
                    case "POST":
                    default:
                        call = client.post(targetUri, request.getBody());
                        break;
                }
            } else {
                // 使用带请求头的API
                log.info("processRequest with headers: {}", headers);
                switch (method) {
                    case "GET":
                        call = client.get(targetUri, headers);
                        break;
                    case "POST":
                    default:
                        call = client.post(targetUri, headers, request.getBody());
                        break;
                }
            }
            // 计算请求耗时
            long elapsedTime = System.currentTimeMillis() - startTime;
            log.info("processRequest model request time: {}ms", elapsedTime);

            // 检查是否超时
            boolean isTimeout = elapsedTime > MODEL_REQUEST_TIMEOUT;
            log.info("processRequest isTimeout{} ", isTimeout);

            Response<ResponseBody> res = call.execute();
            ResponseInfo result;
            if (res.isSuccessful() && res.body() != null) {
                String rawBody = res.body().string(); // 原始返回内容（字符串/JSON/数字）
                log.info("processRequest rawBody: {}", rawBody);
                MediaType mediaType = res.body().contentType();
                log.info("processRequest mediaType: {}", mediaType);

                result = handleResponseByContentType(rawBody, mediaType);
            } else {
                log.warn("调用失败 code={}, msg={}", res.code(), res.message());
                //this.releaseModelToken(token, false);
                throw new RuntimeException("模型服务调用失败: " + res.code());
                //return ResponseInfo.fail(ResponseEnum.FAILURE.getCode(), "处理模型代理请求异常: " + res.message());
            }

            // 释放令牌回令牌桶
            this.releaseModelToken(token, false);
            
            // 返回模型服务的响应
            return result;
        } catch (Exception e) {
            log.error("processRequest 处理模型代理请求异常", e);
            // 发生异常时也需要释放令牌
            this.releaseModelToken(token, false);
            return ResponseInfo.fail(ResponseEnum.FAILURE.getCode(), "处理模型代理请求异常: " + e.getMessage());
        }
    }

    /**
     * 根据内容类型处理响应体
     *
     * @param rawBody 原始响应体
     * @param mediaType 媒体类型
     * @return 处理后的响应
     */
    private ResponseInfo handleResponseByContentType(String rawBody, MediaType mediaType) {
        if (mediaType != null) {
            String contentType = mediaType.toString().toLowerCase();

            if (contentType.contains("application/json")) {
                // JSON格式，尝试解析为对象后返回
                try {
                    Object jsonObj = objectMapper.readValue(rawBody, Object.class);
                    return ResponseInfo.success(jsonObj);
                } catch (Exception e) {
                    log.warn("JSON解析失败，以字符串返回", e);
                    return ResponseInfo.success(rawBody);
                }
            } else if (contentType.contains("text/")) {
                // 文本格式，直接返回字符串
                return ResponseInfo.success(rawBody);
            } else if (contentType.contains("application/xml") || contentType.contains("text/xml")) {
                // XML格式，以字符串返回
                return ResponseInfo.success(rawBody);
            } else {
                // 其他格式，以字符串返回
                return ResponseInfo.success(rawBody);
            }
        } else {
            // 没有Content-Type，默认以字符串返回
            return ResponseInfo.success(rawBody);
        }
    }

    /**
     * 从令牌桶中获取可用的模型令牌
     */
    @Override
    public ModelTokenDto acquireModelToken(String modelName) {
        String tokenBucketKey = RedisConstants.MODEL_TOKEN_PREFIX + modelName;
        String tempTaskQueueKey = taskBucketKey();

        // 使用Lua脚本工具获取脚本
        DefaultRedisScript<String> script = LuaScriptUtil.getAcquireTokenScript();
        List<String> keys = Arrays.asList(tokenBucketKey, tempTaskQueueKey);
        String currentTime = String.valueOf(System.currentTimeMillis() / 1000);

        try {
            String tokenStr = redisTemplate.execute(script, keys, currentTime);
            log.info("acquireModelToken tokenStr: {}", tokenStr);

            if (tokenStr == null) {
                log.info("acquireModelToken 模型 {} 没有可用的令牌", modelName);
                return null;
            }

            ModelTokenDto token = objectMapper.readValue(tokenStr, ModelTokenDto.class);
            log.info("acquireModelToken token {}: {}", modelName, tokenStr);
            return token;
        } catch (Exception e) {
            log.error("acquireModelToken error", e);
            return null;
        }
    }

    /**
     * 释放模型令牌
     */
    @Override
    public boolean releaseModelToken(ModelTokenDto token, boolean isTimeout) {
        log.info("releaseModelToken token isTimeout {}: {}", token, isTimeout);

        if (token == null) {
            return false;
        }

        try {
            String tokenStr = objectMapper.writeValueAsString(token);
            String modelName = token.getModelName();
            String tokenBucketKey = RedisConstants.MODEL_TOKEN_PREFIX + modelName;
            String tempTaskQueueKey = taskBucketKey();
            log.info("releaseModelToken tokenStr modelName {}: {}", tokenStr, modelName);

            // 使用Lua脚本工具获取脚本
            DefaultRedisScript<Long> script;
            if (isTimeout) {
                script = LuaScriptUtil.getTimeoutHandlingScript();
            } else {
                script = LuaScriptUtil.getReleaseTokenScript();
            }

            List<String> keys = Arrays.asList(tempTaskQueueKey, tokenBucketKey);

            Long result = redisTemplate.execute(script, keys, tokenStr);
            log.info("releaseModelToken result {} ", result);

            if (result != null && result > 0) {
                log.info("releaseModelToken 释放模型 {} 的令牌成功: {}", modelName, tokenStr);
                return true;
            } else {
                log.info("releaseModelToken释放模型 {} 的令牌失败（可能已被其他进程释放）: {}", modelName, tokenStr);
                return false;
            }
        } catch (Exception e) {
            log.error("releaseModelToken 释放令牌时发生错误", e);
            return false;
        }
    }

    private String taskBucketKey() {
        return RedisConstants.TASK_BUCKET_KEY;
    }

} 
```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/ModelProxyRequest#