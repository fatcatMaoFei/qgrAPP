package com.qiuguanru.backend.admin.dto;

import com.qiuguanru.backend.media.MediaType;

import java.time.Instant;

public record AdminMediaDto(
        Long id,
        Long noteId,
        String noteTitle,
        Long courseId,
        String courseName,
        Long userId,
        String username,
        MediaType type,
        String url,
        String originalName,
        String contentType,
        long sizeBytes,
        Instant createdAt
) {
}

