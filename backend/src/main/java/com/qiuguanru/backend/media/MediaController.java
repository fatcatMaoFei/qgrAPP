package com.qiuguanru.backend.media;

import com.qiuguanru.backend.media.dto.MediaDto;
import com.qiuguanru.backend.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class MediaController {
    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/api/notes/{noteId}/media")
    public MediaDto upload(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long noteId,
            @RequestParam("file") MultipartFile file
    ) {
        return mediaService.addToNote(user.id(), noteId, file);
    }

    @DeleteMapping("/api/media/{mediaId}")
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long mediaId) {
        mediaService.deleteOwned(user.id(), mediaId);
    }
}

