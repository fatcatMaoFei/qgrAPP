package com.qiuguanru.backend.auth.dto;

import com.qiuguanru.backend.account.Role;

public record UserInfoDto(
        Long id,
        String username,
        Role role
) {
}

