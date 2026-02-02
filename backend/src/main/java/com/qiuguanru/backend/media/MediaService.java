package com.qiuguanru.backend.media;

import com.qiuguanru.backend.common.error.ApiException;
import com.qiuguanru.backend.config.AppProperties;
import com.qiuguanru.backend.media.dto.MediaDto;
import com.qiuguanru.backend.note.Note;
import com.qiuguanru.backend.note.NoteService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.UUID;

@Service
public class MediaService {
    private final AppProperties appProperties;
    private final MediaRepository mediaRepository;
    private final NoteService noteService;

    public MediaService(AppProperties appProperties, MediaRepository mediaRepository, NoteService noteService) {
        this.appProperties = appProperties;
        this.mediaRepository = mediaRepository;
        this.noteService = noteService;
    }

    @Transactional
    public MediaDto addToNote(Long userId, Long noteId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY_FILE", "请选择文件");
        }

        Note note = noteService.requireOwnedNote(userId, noteId);

        String originalName = file.getOriginalFilename();
        String ext = StringUtils.getFilenameExtension(originalName);
        String fileName = UUID.randomUUID() + (ext == null || ext.isBlank() ? "" : "." + ext);

        Path uploadDir = Paths.get(appProperties.getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "UPLOAD_DIR_ERROR", "创建上传目录失败");
        }

        Path dest = uploadDir.resolve(fileName);
        try {
            Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "UPLOAD_FAILED", "上传失败");
        }

        String contentType = file.getContentType();
        MediaType mediaType = guessType(contentType);

        Media media = new Media();
        media.setNote(note);
        media.setType(mediaType);
        media.setUrl("/uploads/" + fileName);
        media.setStoragePath(dest.toString());
        media.setOriginalName(originalName);
        media.setContentType(contentType);
        media.setSizeBytes(file.getSize());
        media.setCreatedAt(Instant.now());

        mediaRepository.save(media);
        return toDto(media);
    }

    @Transactional
    public void deleteOwned(Long userId, Long mediaId) {
        Media media = mediaRepository.findByIdAndUserId(mediaId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEDIA_NOT_FOUND", "附件不存在"));
        deleteFileQuietly(media.getStoragePath());
        mediaRepository.delete(media);
    }

    @Transactional
    public void adminDelete(Long mediaId) {
        Media media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEDIA_NOT_FOUND", "附件不存在"));
        deleteFileQuietly(media.getStoragePath());
        mediaRepository.delete(media);
    }

    private static MediaType guessType(String contentType) {
        if (contentType == null) {
            return MediaType.OTHER;
        }
        if (contentType.startsWith("image/")) {
            return MediaType.IMAGE;
        }
        if (contentType.startsWith("video/")) {
            return MediaType.VIDEO;
        }
        if ("application/pdf".equalsIgnoreCase(contentType)) {
            return MediaType.PDF;
        }
        return MediaType.OTHER;
    }

    private static void deleteFileQuietly(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(storagePath));
        } catch (IOException ignored) {
        }
    }

    private static MediaDto toDto(Media m) {
        return new MediaDto(
                m.getId(),
                m.getType(),
                m.getUrl(),
                m.getOriginalName(),
                m.getContentType(),
                m.getSizeBytes(),
                m.getCreatedAt()
        );
    }
}

