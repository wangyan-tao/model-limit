package com.starfactory.model.server.service;

import org.springframework.stereotype.Component;

/**
 * description: 后门服务
 */
@Component
public interface ManageService {

    void refreshTokenBucket();
}
