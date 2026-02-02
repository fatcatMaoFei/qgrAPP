package com.qiuguanru.backend.search.dto;

import java.time.Instant;

public record SearchResultDto(
        Long noteId,
        Long courseId,
        String courseName,
        String noteTitle,
        String snippet,
        Instant createdAt
) {
}

