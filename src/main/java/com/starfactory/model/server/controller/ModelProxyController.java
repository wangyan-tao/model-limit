package com.starfactory.model.server.controller;

import com.starfactory.model.server.common.model.response.ResponseInfo;
import com.starfactory.model.server.shared.request.ModelProxyRequest;
import com.starfactory.model.server.service.ModelProxyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 模型代理控制器
 *
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ModelProxyController {

    private final ModelProxyService modelProxyService;

    /**
     * 非流式对话接口
     * 用于一次性获取模型完整回答的对话接口，适用于非流式模型或请求-响应式调用
     *
     * @param request 代理请求，包含以下主要参数：
     *               - modelName: 模型名称
     *               - method: 请求方法（POST、GET等）
     *               - targetUri: 目标URI路径
     *               - body: 请求体参数
     *               - header: 自定义请求头参数
     * @return 代理响应
     */
    @PostMapping("/api/v1/model/proxy")
    public ResponseInfo proxyRequest(@Valid @RequestBody ModelProxyRequest request) {
        log.info("proxyRequest modelName={}, targetUri={}", request.getModelName(), request.getTargetUri());
        return modelProxyService.processRequest(request);
    }
} 