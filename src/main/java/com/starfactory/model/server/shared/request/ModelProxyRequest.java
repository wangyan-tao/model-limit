package com.starfactory.model.server.shared.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 模型代理请求
 */
@Data
public class ModelProxyRequest {

    /**
     * 模型名称，决定从哪个令牌桶取令牌
     */
    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    /**
     * 请求方法，如 POST、GET 等
     * 此字段变为可选。如果客户端不传递，model-server将从Nacos配置中获取对应模型的默认请求方式。
     */
    private String method;

    /**
     * 目标模型的业务请求路径
     * 此字段变为可选。如果客户端不传递，model-server将从Nacos配置中自动获取。
     */
    private String targetUri;

    /**
     * 请求体参数，透传给目标模型地址
     */
    private Map<String, Object> body;
    
    /**
     * 请求头参数，透传给目标模型地址
     */
    private Map<String, String> header;
} 