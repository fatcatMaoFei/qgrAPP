package com.qiuguanru.backend.course;

import com.qiuguanru.backend.course.dto.CourseCreateRequest;
import com.qiuguanru.backend.course.dto.CourseDto;
import com.qiuguanru.backend.course.dto.CourseUpdateRequest;
import com.qiuguanru.backend.security.AuthUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseDto> list(@AuthenticationPrincipal AuthUser user) {
        return courseService.list(user.id());
    }

    @PostMapping
    public CourseDto create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody CourseCreateRequest request) {
        return courseService.create(user.id(), request);
    }

    @PutMapping("/{courseId}")
    public CourseDto update(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long courseId,
            @Valid @RequestBody CourseUpdateRequest request
    ) {
        return courseService.update(user.id(), courseId, request);
    }

    @DeleteMapping("/{courseId}")
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long courseId) {
        courseService.delete(user.id(), courseId);
    }
}

