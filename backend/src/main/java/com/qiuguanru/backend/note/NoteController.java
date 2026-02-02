package com.qiuguanru.backend.note;

import com.qiuguanru.backend.note.dto.NoteCreateRequest;
import com.qiuguanru.backend.note.dto.NoteDto;
import com.qiuguanru.backend.note.dto.NoteUpdateRequest;
import com.qiuguanru.backend.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/api/courses/{courseId}/notes")
    public List<NoteDto> listInCourse(@AuthenticationPrincipal AuthUser user, @PathVariable Long courseId) {
        return noteService.listInCourse(user.id(), courseId);
    }

    @PostMapping("/api/courses/{courseId}/notes")
    public NoteDto create(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long courseId,
            @Valid @RequestBody NoteCreateRequest request
    ) {
        return noteService.create(user.id(), courseId, request);
    }

    @GetMapping("/api/notes/{noteId}")
    public NoteDto get(@AuthenticationPrincipal AuthUser user, @PathVariable Long noteId) {
        return noteService.get(user.id(), noteId);
    }

    @PutMapping("/api/notes/{noteId}")
    public NoteDto update(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long noteId,
            @Valid @RequestBody NoteUpdateRequest request
    ) {
        return noteService.update(user.id(), noteId, request);
    }

    @DeleteMapping("/api/notes/{noteId}")
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long noteId) {
        noteService.delete(user.id(), noteId);
    }
}

