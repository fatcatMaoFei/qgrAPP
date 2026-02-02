package com.qiuguanru.backend.note.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteCreateRequest(
        @NotBlank(message = "笔记标题不能为空")
        @Size(max = 200, message = "笔记标题最长 200")
        String title,

        String content
) {
}

