package com.qiuguanru.backend.admin;

import com.qiuguanru.backend.admin.dto.AdminNoteDto;
import com.qiuguanru.backend.admin.dto.PageResponse;
import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.note.NoteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/notes")
public class AdminNotesController {
    private final AdminQueryService adminQueryService;
    private final NoteRepository noteRepository;

    public AdminNotesController(AdminQueryService adminQueryService, NoteRepository noteRepository) {
        this.adminQueryService = adminQueryService;
        this.noteRepository = noteRepository;
    }

    @GetMapping
    public PageResponse<AdminNoteDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return adminQueryService.notes(page, size);
    }

    @DeleteMapping("/{noteId}")
    public void delete(@PathVariable Long noteId) {
        if (!noteRepository.existsById(noteId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "NOTE_NOT_FOUND", "笔记不存在");
        }
        noteRepository.deleteById(noteId);
    }
}

