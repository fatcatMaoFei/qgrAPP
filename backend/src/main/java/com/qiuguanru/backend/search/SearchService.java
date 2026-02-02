package com.qiuguanru.backend.search;

import com.qiuguanru.backend.note.NoteRepository;
import com.qiuguanru.backend.search.dto.SearchResultDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SearchService {
    private final NoteRepository noteRepository;

    public SearchService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    @Transactional(readOnly = true)
    public List<SearchResultDto> global(Long userId, String q) {
        return noteRepository.searchGlobal(userId, q).stream()
                .map(n -> new SearchResultDto(
                        n.getId(),
                        n.getCourse().getId(),
                        n.getCourse().getName(),
                        n.getTitle(),
                        snippet(n.getContent(), q),
                        n.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SearchResultDto> inCourse(Long userId, Long courseId, String q) {
        return noteRepository.searchInCourse(userId, courseId, q).stream()
                .map(n -> new SearchResultDto(
                        n.getId(),
                        n.getCourse().getId(),
                        n.getCourse().getName(),
                        n.getTitle(),
                        snippet(n.getContent(), q),
                        n.getCreatedAt()
                ))
                .toList();
    }

    private static String snippet(String content, String q) {
        if (content == null || content.isBlank()) {
            return "";
        }
        String text = content.strip();
        if (q == null || q.isBlank()) {
            return limit(text, 80);
        }
        String lower = text.toLowerCase();
        String qLower = q.toLowerCase();
        int idx = lower.indexOf(qLower);
        if (idx < 0) {
            return limit(text, 80);
        }
        int start = Math.max(0, idx - 20);
        int end = Math.min(text.length(), idx + qLower.length() + 20);
        String part = text.substring(start, end);
        if (start > 0) {
            part = "..." + part;
        }
        if (end < text.length()) {
            part = part + "...";
        }
        return part;
    }

    private static String limit(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max) + "...";
    }
}

