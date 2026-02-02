package com.qiuguanru.backend.admin.dto;

import java.time.Instant;

public record AdminCourseDto(
        Long id,
        Long userId,
        String username,
        String name,
        String semester,
        String classTime,
        Instant createdAt,
        Instant updatedAt
) {
}

