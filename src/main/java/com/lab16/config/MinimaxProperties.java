package com.lab16.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Spring configuration for minimax support.
 */
@Data
@Component
@ConfigurationProperties(prefix = "lab16.minimax")
public class MinimaxProperties {

    private String apiKey;
    private String groupId;
    private String model;
    private String endpoint;
    private Double temperature = 0.7;
    private Integer maxTokens = 1024;
}
