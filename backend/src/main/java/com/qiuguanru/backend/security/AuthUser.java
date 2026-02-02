package com.qiuguanru.backend.security;

import com.qiuguanru.backend.account.Role;

public record AuthUser(Long id, String username, Role role) {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}

