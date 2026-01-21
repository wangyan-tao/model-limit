package com.starfactory.model.server.service.impl;

import com.starfactory.model.server.initializer.TokenBucketInitializer;
import com.starfactory.model.server.service.ManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * description: 后门服务
 */
@Slf4j
@Service
public class ManageServiceImpl implements ManageService {

    @Autowired
    private TokenBucketInitializer tokenBucketInitializer;
    @Override
    public void refreshTokenBucket() {
        log.info("------------------------refreshTokenBucket start----------------------------");
        tokenBucketInitializer.initTokenBuckets();
        log.info("------------------------refreshTokenBucket end----------------------------");

    }
}
