package com.rasberryspotify.backend.storage;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "spring.cloud.aws.s3")
public class StorageProperties {
    private String bucket;
    private String endpoint;
    private String publicEndpoint;
    private boolean pathStyleAccessEnabled = true;
}