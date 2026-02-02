package com.qiuguanru.backend.course.dto;

import java.time.Instant;

public record CourseDto(
        Long id,
        String name,
        String semester,
        String classTime,
        Instant createdAt,
        Instant updatedAt
) {
}

