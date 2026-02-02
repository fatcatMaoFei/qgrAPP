package com.qiuguanru.backend.admin.dto;

import com.qiuguanru.backend.account.Role;

import java.time.Instant;

public record AdminUserDto(
        Long id,
        String username,
        Role role,
        Instant createdAt
) {
}

