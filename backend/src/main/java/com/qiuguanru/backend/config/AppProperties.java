package com.qiuguanru.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private Jwt jwt = new Jwt();
    private String uploadDir = "./uploads";
    private Admin admin = new Admin();

    @Data
    public static class Jwt {
        private String secret = "change-me";
        private long ttlHours = 168;
    }

    @Data
    public static class Admin {
        private String username = "admin";
        private String password = "admin123456";
    }
}

