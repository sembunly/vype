package com.sembunly.vype.modules.media.controller;

import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.media.dto.MediaDtos;
import com.sembunly.vype.modules.media.service.MediaService;
import com.sembunly.vype.security.service.AuthPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@Tag(name = "Media")
public class MediaController {
    private final MediaService media;

    public MediaController(MediaService media) { this.media = media; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<MediaDtos.MediaResponse> upload(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(media.upload(principal.id(), file));
    }

    @GetMapping
    PageResponse<MediaDtos.MediaResponse> list(@AuthenticationPrincipal AuthPrincipal principal,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return media.list(principal.id(), page, size);
    }

    @GetMapping("/{mediaId}")
    MediaDtos.MediaResponse get(@AuthenticationPrincipal AuthPrincipal principal,
                                @PathVariable UUID mediaId) {
        return media.get(principal.id(), mediaId);
    }

    @GetMapping("/{mediaId}/url")
    MediaDtos.PresignedUrlResponse presignedUrl(@AuthenticationPrincipal AuthPrincipal principal,
                                                @PathVariable UUID mediaId) {
        return media.presignedUrl(principal.id(), mediaId);
    }

    @GetMapping("/{mediaId}/content")
    ResponseEntity<Void> content(@AuthenticationPrincipal AuthPrincipal principal,
                                 @PathVariable UUID mediaId) {
        URI location = media.contentUrl(principal.id(), mediaId);
        return ResponseEntity.status(HttpStatus.FOUND).location(location).build();
    }

    @DeleteMapping("/{mediaId}")
    ResponseEntity<Void> delete(@AuthenticationPrincipal AuthPrincipal principal,
                                @PathVariable UUID mediaId) {
        media.delete(principal.id(), mediaId);
        return ResponseEntity.noContent().build();
    }
}
