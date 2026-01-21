package com.starfactory.model.server.controller;

/**
 * author: tianc
 * createTime: 2025/4/3 10:45
 * description:
 */

import com.starfactory.model.server.common.model.response.ResponseInfo;
import com.starfactory.model.server.service.ManageService;
import com.starfactory.model.server.service.ModelProxyService;
import com.starfactory.model.server.shared.request.ModelProxyRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 刷新令牌桶
 */
@Slf4j
@RestController
@RequestMapping("/manage")
public class ManageController {

    @Autowired
    private ManageService manageService;

    /**
     * 刷新令牌桶后门
     *
     * @return 代理响应
     */
    @PostMapping("/refresh-token-bucket")
    public ResponseInfo<String> refreshTokenBucket() {
        manageService.refreshTokenBucket();
        return ResponseInfo.success();
    }
}