package com.example.usermanagement.config;

import lombok.Data;
import lombok.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
@Primary
public class JwtConfig {
    @NonNull
    private String secretKey;
    private long expiration;
}

