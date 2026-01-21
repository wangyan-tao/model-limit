package com.starfactory.model.server.config;

/**
 * author: tianc
 * createTime: 2025/4/2 16:56
 * description:
 */
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "model.server")
public class ModelPoolConfig {

    private List<ModelConfig> models;

    @Data
    public static class ModelConfig {
        private String modelName;
        private String modelType;
        private Integer defaultMaxConcurrency;
        private List<ModelEndpoint> modelEndpoints;
    }

    @Data
    public static class ModelEndpoint {
        private String url;
        private Integer maxConcurrency;
    }
}

