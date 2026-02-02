package com.qiuguanru.backend.admin;

import com.qiuguanru.backend.account.AccountRepository;
import com.qiuguanru.backend.admin.dto.*;
import com.qiuguanru.backend.course.CourseRepository;
import com.qiuguanru.backend.media.MediaRepository;
import com.qiuguanru.backend.note.NoteRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminQueryService {
    private final AccountRepository accountRepository;
    private final CourseRepository courseRepository;
    private final NoteRepository noteRepository;
    private final MediaRepository mediaRepository;

    public AdminQueryService(
            AccountRepository accountRepository,
            CourseRepository courseRepository,
            NoteRepository noteRepository,
            MediaRepository mediaRepository
    ) {
        this.accountRepository = accountRepository;
        this.courseRepository = courseRepository;
        this.noteRepository = noteRepository;
        this.mediaRepository = mediaRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserDto> users(int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var p = accountRepository.findAll(pageable);
        var items = p.getContent().stream()
                .map(a -> new AdminUserDto(a.getId(), a.getUsername(), a.getRole(), a.getCreatedAt()))
                .toList();
        return new PageResponse<>(items, p.getTotalElements(), page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminCourseDto> courses(int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var p = courseRepository.findAll(pageable);
        var items = p.getContent().stream()
                .map(c -> new AdminCourseDto(
                        c.getId(),
                        c.getUser().getId(),
                        c.getUser().getUsername(),
                        c.getName(),
                        c.getSemester(),
                        c.getClassTime(),
                        c.getCreatedAt(),
                        c.getUpdatedAt()
                ))
                .toList();
        return new PageResponse<>(items, p.getTotalElements(), page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminNoteDto> notes(int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var p = noteRepository.findAll(pageable);
        var items = p.getContent().stream()
                .map(n -> new AdminNoteDto(
                        n.getId(),
                        n.getCourse().getId(),
                        n.getCourse().getName(),
                        n.getCourse().getUser().getId(),
                        n.getCourse().getUser().getUsername(),
                        n.getTitle(),
                        n.getCreatedAt(),
                        n.getUpdatedAt()
                ))
                .toList();
        return new PageResponse<>(items, p.getTotalElements(), page, size);
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminMediaDto> media(int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        var p = mediaRepository.findAll(pageable);
        var items = p.getContent().stream()
                .map(m -> new AdminMediaDto(
                        m.getId(),
                        m.getNote().getId(),
                        m.getNote().getTitle(),
                        m.getNote().getCourse().getId(),
                        m.getNote().getCourse().getName(),
                        m.getNote().getCourse().getUser().getId(),
                        m.getNote().getCourse().getUser().getUsername(),
                        m.getType(),
                        m.getUrl(),
                        m.getOriginalName(),
                        m.getContentType(),
                        m.getSizeBytes(),
                        m.getCreatedAt()
                ))
                .toList();
        return new PageResponse<>(items, p.getTotalElements(), page, size);
    }
}

