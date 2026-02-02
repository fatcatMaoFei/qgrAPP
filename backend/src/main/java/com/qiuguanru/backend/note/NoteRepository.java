package com.qiuguanru.backend.note;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    @Query("""
            select n from Note n
            join n.course c
            where n.id = :noteId and c.user.id = :userId
            """)
    Optional<Note> findByIdAndUserId(@Param("noteId") Long noteId, @Param("userId") Long userId);

    @Query("""
            select n from Note n
            join n.course c
            where c.user.id = :userId
              and (:q is null or :q = '' or lower(n.title) like lower(concat('%', :q, '%')) or lower(n.content) like lower(concat('%', :q, '%')))
            order by n.createdAt desc
            """)
    List<Note> searchGlobal(@Param("userId") Long userId, @Param("q") String q);

    @Query("""
            select n from Note n
            join n.course c
            where c.user.id = :userId and c.id = :courseId
              and (:q is null or :q = '' or lower(n.title) like lower(concat('%', :q, '%')) or lower(n.content) like lower(concat('%', :q, '%')))
            order by n.createdAt desc
            """)
    List<Note> searchInCourse(@Param("userId") Long userId, @Param("courseId") Long courseId, @Param("q") String q);
}

