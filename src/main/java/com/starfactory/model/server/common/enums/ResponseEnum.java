package com.starfactory.model.server.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author heartingme
 */
@AllArgsConstructor
@Getter
public enum ResponseEnum {

    /**
     * 请求成功
     */
    SUCCESS("10000", "调用成功"),

    /**
     * 失败
     */
    FAILURE("500", "服务异常"),

    /**
     * 业务异常
     */
    PARAM_CHECK_ERROR("10001", "参数校验异常"),

    /**
     * 限流相关
     */
    MODEL_TOKEN_EMPTY("20001", "模型令牌桶为空");

    private final String code;

    private final String message;

}
