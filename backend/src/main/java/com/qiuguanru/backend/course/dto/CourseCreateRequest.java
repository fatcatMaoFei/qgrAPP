package com.qiuguanru.backend.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourseCreateRequest(
        @NotBlank(message = "课程名称不能为空")
        @Size(max = 100, message = "课程名称最长 100")
        String name,

        @Size(max = 100, message = "学期最长 100")
        String semester,

        @Size(max = 100, message = "上课时间最长 100")
        String classTime
) {
}

