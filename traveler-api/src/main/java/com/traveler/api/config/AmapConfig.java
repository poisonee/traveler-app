package com.traveler.api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "amap")
public class AmapConfig {
    /** Web端JS API Key */
    private String webKey = "6e0e2389e36b86d73f38e12dc18f2a5e";
    /** Web服务 Key */
    private String serviceKey = "829380c50d9152d92a781166e325120e";
}
