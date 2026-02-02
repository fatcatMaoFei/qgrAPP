package com.qiuguanru.backend.media.dto;

import com.qiuguanru.backend.media.MediaType;

import java.time.Instant;

public record MediaDto(
        Long id,
        MediaType type,
        String url,
        String originalName,
        String contentType,
        long sizeBytes,
        Instant createdAt
) {
}

