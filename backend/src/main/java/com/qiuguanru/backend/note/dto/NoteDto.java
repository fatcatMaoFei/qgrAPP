package com.qiuguanru.backend.note.dto;

import com.qiuguanru.backend.media.dto.MediaDto;

import java.time.Instant;
import java.util.List;

public record NoteDto(
        Long id,
        Long courseId,
        String title,
        String content,
        Instant createdAt,
        Instant updatedAt,
        List<MediaDto> media
) {
}

