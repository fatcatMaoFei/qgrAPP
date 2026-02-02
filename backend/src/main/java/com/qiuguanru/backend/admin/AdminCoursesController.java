package com.qiuguanru.backend.admin;

import com.qiuguanru.backend.admin.dto.AdminCourseDto;
import com.qiuguanru.backend.admin.dto.PageResponse;
import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.course.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
public class AdminCoursesController {
    private final AdminQueryService adminQueryService;
    private final CourseRepository courseRepository;

    public AdminCoursesController(AdminQueryService adminQueryService, CourseRepository courseRepository) {
        this.adminQueryService = adminQueryService;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public PageResponse<AdminCourseDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return adminQueryService.courses(page, size);
    }

    @DeleteMapping("/{courseId}")
    public void delete(@PathVariable Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "课程不存在");
        }
        courseRepository.deleteById(courseId);
    }
}

