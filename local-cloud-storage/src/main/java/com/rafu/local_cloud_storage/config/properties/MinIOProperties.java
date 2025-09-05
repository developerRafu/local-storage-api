package com.rafu.local_cloud_storage.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("minio")
@Getter
@Setter
public class MinIOProperties {
    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String defaultBucket;
    private boolean secure;
}
