package com.starfactory.model.server.service;

import com.starfactory.model.server.common.model.response.ResponseInfo;
import com.starfactory.model.server.shared.request.ModelProxyRequest;
import com.starfactory.model.server.shared.dto.ModelTokenDto;

/**
 * 模型代理服务接口
 */
public interface ModelProxyService {

    /**
     * 处理模型代理请求
     * 
     * @param request 代理请求
     * @return 代理响应
     */
    ResponseInfo processRequest(ModelProxyRequest request);
    
    /**
     * 从令牌桶获取模型令牌
     * 
     * @param modelName 模型名称
     * @return 模型令牌，如果没有可用令牌则返回null
     */
    ModelTokenDto acquireModelToken(String modelName);
    
    /**
     * 释放模型令牌回令牌桶
     * 
     * @param token 模型令牌
     * @param isTimeout 是否因为超时而释放
     * @return 是否释放成功
     */
    boolean releaseModelToken(ModelTokenDto token, boolean isTimeout);
} 