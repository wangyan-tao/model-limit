package com.starfactory.model.server.shared.dto;

/**
 * author: tianc
 * createTime: 2025/4/2 16:59
 * description: 模型令牌数据
 */
import lombok.Data;

@Data
public class ModelTokenDto {

    private String modelName;
    private String modelType;
    private String url;
    private String method; // 默认 POST，你也可以从配置中支持不同方式
    private String uuid;
}

