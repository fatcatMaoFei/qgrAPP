package com.qiuguanru.backend.auth.dto;

public record AuthResponse(
        String token,
        UserInfoDto user
) {
}

