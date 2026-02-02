package com.qiuguanru.backend.course;

import com.qiuguanru.backend.account.Account;
import com.qiuguanru.backend.account.AccountRepository;
import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.course.dto.CourseCreateRequest;
import com.qiuguanru.backend.course.dto.CourseDto;
import com.qiuguanru.backend.course.dto.CourseUpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final AccountRepository accountRepository;

    public CourseService(CourseRepository courseRepository, AccountRepository accountRepository) {
        this.courseRepository = courseRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> list(Long userId) {
        return courseRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(CourseService::toDto)
                .toList();
    }

    @Transactional
    public CourseDto create(Long userId, CourseCreateRequest request) {
        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或用户不存在"));

        Instant now = Instant.now();
        Course course = new Course();
        course.setUser(user);
        course.setName(request.name());
        course.setSemester(request.semester());
        course.setClassTime(request.classTime());
        course.setCreatedAt(now);
        course.setUpdatedAt(now);

        courseRepository.save(course);
        return toDto(course);
    }

    @Transactional
    public CourseDto update(Long userId, Long courseId, CourseUpdateRequest request) {
        Course course = courseRepository.findByIdAndUserId(courseId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "课程不存在"));

        course.setName(request.name());
        course.setSemester(request.semester());
        course.setClassTime(request.classTime());
        course.setUpdatedAt(Instant.now());
        courseRepository.save(course);
        return toDto(course);
    }

    @Transactional
    public void delete(Long userId, Long courseId) {
        if (!courseRepository.existsByIdAndUserId(courseId, userId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "课程不存在");
        }
        courseRepository.deleteById(courseId);
    }

    @Transactional(readOnly = true)
    public Course requireOwnedCourse(Long userId, Long courseId) {
        return courseRepository.findByIdAndUserId(courseId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND", "课程不存在"));
    }

    private static CourseDto toDto(Course c) {
        return new CourseDto(
                c.getId(),
                c.getName(),
                c.getSemester(),
                c.getClassTime(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}

