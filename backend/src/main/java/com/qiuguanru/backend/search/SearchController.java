package com.qiuguanru.backend.search;

import com.qiuguanru.backend.search.dto.SearchResultDto;
import com.qiuguanru.backend.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SearchController {
    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/api/search")
    public List<SearchResultDto> global(@AuthenticationPrincipal AuthUser user, @RequestParam(name = "q", required = false) String q) {
        return searchService.global(user.id(), q);
    }

    @GetMapping("/api/courses/{courseId}/search")
    public List<SearchResultDto> inCourse(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long courseId,
            @RequestParam(name = "q", required = false) String q
    ) {
        return searchService.inCourse(user.id(), courseId, q);
    }
}
