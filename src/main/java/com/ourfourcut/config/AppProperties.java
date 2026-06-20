package com.ourfourcut.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String uploadDir,
        Cors cors,
        Admin admin
) {
    public record Cors(String allowedOrigins) {}

    /**
     * 초기 관리자 계정 자동 생성용 설정
     */
    public record Admin(String username, String password) {}
}
