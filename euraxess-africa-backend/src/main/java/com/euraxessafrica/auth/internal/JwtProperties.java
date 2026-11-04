package com.euraxessafrica.auth.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.security.jwt")
record JwtProperties(
        String secret,
        String issuer,
        Duration accessTokenTtl
) {
    JwtProperties {
        if (issuer == null || issuer.isBlank()) {
            issuer = "euraxess-africa";
        }
        if (accessTokenTtl == null) {
            accessTokenTtl = Duration.ofHours(1);
        }
    }
}
