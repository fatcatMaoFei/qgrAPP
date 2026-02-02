package com.qiuguanru.backend.admin.dto;

import java.time.Instant;

public record AdminNoteDto(
        Long id,
        Long courseId,
        String courseName,
        Long userId,
        String username,
        String title,
        Instant createdAt,
        Instant updatedAt
) {
}

