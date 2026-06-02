package com.company.akb.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "akb.jwt")
public record JwtProperties(
    String issuer,
    String secret,
    long accessTtlSeconds,
    long refreshTtlSeconds
) {
}

