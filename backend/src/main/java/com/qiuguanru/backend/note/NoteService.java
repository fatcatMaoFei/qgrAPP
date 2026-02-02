package com.qiuguanru.backend.note;

import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.course.Course;
import com.qiuguanru.backend.course.CourseService;
import com.qiuguanru.backend.media.MediaRepository;
import com.qiuguanru.backend.media.dto.MediaDto;
import com.qiuguanru.backend.note.dto.NoteCreateRequest;
import com.qiuguanru.backend.note.dto.NoteDto;
import com.qiuguanru.backend.note.dto.NoteUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NoteService {
    private final NoteRepository noteRepository;
    private final CourseService courseService;
    private final MediaRepository mediaRepository;

    public NoteService(NoteRepository noteRepository, CourseService courseService, MediaRepository mediaRepository) {
        this.noteRepository = noteRepository;
        this.courseService = courseService;
        this.mediaRepository = mediaRepository;
    }

    @Transactional(readOnly = true)
    public List<NoteDto> listInCourse(Long userId, Long courseId) {
        courseService.requireOwnedCourse(userId, courseId);
        return noteRepository.findByCourseIdOrderByCreatedAtDesc(courseId).stream()
                .map(n -> toDto(n, List.of()))
                .toList();
    }

    @Transactional
    public NoteDto create(Long userId, Long courseId, NoteCreateRequest request) {
        Course course = courseService.requireOwnedCourse(userId, courseId);
        Instant now = Instant.now();

        Note note = new Note();
        note.setCourse(course);
        note.setTitle(request.title());
        note.setContent(request.content());
        note.setCreatedAt(now);
        note.setUpdatedAt(now);
        noteRepository.save(note);

        return toDto(note, List.of());
    }

    @Transactional(readOnly = true)
    public NoteDto get(Long userId, Long noteId) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTE_NOT_FOUND", "笔记不存在"));

        List<MediaDto> media = mediaRepository.findByNoteIdOrderByCreatedAtAsc(noteId).stream()
                .map(m -> new MediaDto(m.getId(), m.getType(), m.getUrl(), m.getOriginalName(), m.getContentType(), m.getSizeBytes(), m.getCreatedAt()))
                .toList();

        return toDto(note, media);
    }

    @Transactional
    public NoteDto update(Long userId, Long noteId, NoteUpdateRequest request) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTE_NOT_FOUND", "笔记不存在"));

        note.setTitle(request.title());
        note.setContent(request.content());
        note.setUpdatedAt(Instant.now());
        noteRepository.save(note);

        List<MediaDto> media = mediaRepository.findByNoteIdOrderByCreatedAtAsc(noteId).stream()
                .map(m -> new MediaDto(m.getId(), m.getType(), m.getUrl(), m.getOriginalName(), m.getContentType(), m.getSizeBytes(), m.getCreatedAt()))
                .toList();

        return toDto(note, media);
    }

    @Transactional
    public void delete(Long userId, Long noteId) {
        Note note = noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTE_NOT_FOUND", "笔记不存在"));
        noteRepository.delete(note);
    }

    @Transactional(readOnly = true)
    public Note requireOwnedNote(Long userId, Long noteId) {
        return noteRepository.findByIdAndUserId(noteId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOTE_NOT_FOUND", "笔记不存在"));
    }

    private static NoteDto toDto(Note n, List<MediaDto> media) {
        return new NoteDto(
                n.getId(),
                n.getCourse().getId(),
                n.getTitle(),
                n.getContent(),
                n.getCreatedAt(),
                n.getUpdatedAt(),
                media
        );
    }
}

