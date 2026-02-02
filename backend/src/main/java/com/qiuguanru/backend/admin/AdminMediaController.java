package com.qiuguanru.backend.admin;

import com.qiuguanru.backend.admin.dto.AdminMediaDto;
import com.qiuguanru.backend.admin.dto.PageResponse;
import com.qiuguanru.backend.media.MediaRepository;
import com.qiuguanru.backend.media.MediaService;
import com.qiuguanru.backend.common.error.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/media")
public class AdminMediaController {
    private final AdminQueryService adminQueryService;
    private final MediaRepository mediaRepository;
    private final MediaService mediaService;

    public AdminMediaController(AdminQueryService adminQueryService, MediaRepository mediaRepository, MediaService mediaService) {
        this.adminQueryService = adminQueryService;
        this.mediaRepository = mediaRepository;
        this.mediaService = mediaService;
    }

    @GetMapping
    public PageResponse<AdminMediaDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return adminQueryService.media(page, size);
    }

    @DeleteMapping("/{mediaId}")
    public void delete(@PathVariable Long mediaId) {
        if (!mediaRepository.existsById(mediaId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "MEDIA_NOT_FOUND", "附件不存在");
        }
        mediaService.adminDelete(mediaId);
    }
}

