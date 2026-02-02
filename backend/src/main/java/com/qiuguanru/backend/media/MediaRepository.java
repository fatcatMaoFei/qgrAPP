package com.qiuguanru.backend.media;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByNoteIdOrderByCreatedAtAsc(Long noteId);

    @Query("""
            select m from Media m
            join m.note n
            join n.course c
            where m.id = :mediaId and c.user.id = :userId
            """)
    Optional<Media> findByIdAndUserId(@Param("mediaId") Long mediaId, @Param("userId") Long userId);
}

