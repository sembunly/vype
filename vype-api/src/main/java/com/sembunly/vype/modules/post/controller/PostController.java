package com.sembunly.vype.modules.post.controller;

import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.post.dto.PostDtos;
import com.sembunly.vype.modules.post.service.PostService;
import com.sembunly.vype.security.service.AuthPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Posts")
public class PostController {
    private final PostService posts;
    public PostController(PostService posts) { this.posts = posts; }

    @PostMapping("/posts")
    ResponseEntity<PostDtos.PostResponse> create(@AuthenticationPrincipal AuthPrincipal principal,
                                                  @Valid @RequestBody PostDtos.CreatePostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(posts.create(principal.id(), request));
    }

    @GetMapping("/posts/{postId}")
    PostDtos.PostResponse get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable UUID postId) {
        return posts.get(principal.id(), postId);
    }

    @PatchMapping("/posts/{postId}")
    PostDtos.PostResponse update(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable UUID postId,
                                 @Valid @RequestBody PostDtos.UpdatePostRequest request) {
        return posts.update(principal.id(), postId, request);
    }

    @DeleteMapping("/posts/{postId}")
    ResponseEntity<Void> delete(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable UUID postId) {
        posts.delete(principal.id(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{userId}/posts")
    PageResponse<PostDtos.PostResponse> listByUser(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @PathVariable UUID userId,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return posts.listByUser(principal.id(), userId, page, size);
    }
}
