package com.sembunly.vype.modules.social.controller;

import com.sembunly.vype.common.response.PageResponse;
import com.sembunly.vype.modules.social.dto.SocialDtos;
import com.sembunly.vype.modules.social.service.SocialService;
import com.sembunly.vype.security.service.AuthPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/social")
@Tag(name = "Social")
public class SocialController {
    private final SocialService social;

    public SocialController(SocialService social) { this.social = social; }

    @PostMapping("/users/{userId}/follow")
    SocialDtos.FollowResponse follow(@AuthenticationPrincipal AuthPrincipal principal,
                                     @PathVariable UUID userId) {
        return social.follow(principal.id(), userId);
    }

    @DeleteMapping("/users/{userId}/follow")
    ResponseEntity<Void> unfollow(@AuthenticationPrincipal AuthPrincipal principal,
                                  @PathVariable UUID userId) {
        social.unfollow(principal.id(), userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{userId}/followers")
    PageResponse<SocialDtos.UserSummary> followers(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @PathVariable UUID userId,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return social.followers(principal.id(), userId, page, size);
    }

    @GetMapping("/users/{userId}/following")
    PageResponse<SocialDtos.UserSummary> following(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @PathVariable UUID userId,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "20") int size) {
        return social.following(principal.id(), userId, page, size);
    }

    @GetMapping("/users/search")
    PageResponse<SocialDtos.UserSummary> search(@AuthenticationPrincipal AuthPrincipal principal,
                                                @RequestParam String query,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return social.search(principal.id(), query, page, size);
    }

    @GetMapping("/follow-requests")
    PageResponse<SocialDtos.FollowResponse> requests(@AuthenticationPrincipal AuthPrincipal principal,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return social.requests(principal.id(), page, size);
    }

    @PostMapping("/follow-requests/{requestId}/accept")
    SocialDtos.FollowResponse acceptRequest(@AuthenticationPrincipal AuthPrincipal principal,
                                            @PathVariable UUID requestId) {
        return social.acceptRequest(principal.id(), requestId);
    }

    @DeleteMapping("/follow-requests/{requestId}")
    ResponseEntity<Void> rejectRequest(@AuthenticationPrincipal AuthPrincipal principal,
                                       @PathVariable UUID requestId) {
        social.rejectRequest(principal.id(), requestId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{userId}/block")
    SocialDtos.BlockResponse block(@AuthenticationPrincipal AuthPrincipal principal,
                                   @PathVariable UUID userId) {
        return social.block(principal.id(), userId);
    }

    @DeleteMapping("/users/{userId}/block")
    ResponseEntity<Void> unblock(@AuthenticationPrincipal AuthPrincipal principal,
                                 @PathVariable UUID userId) {
        social.unblock(principal.id(), userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/blocks")
    PageResponse<SocialDtos.BlockResponse> blockedUsers(@AuthenticationPrincipal AuthPrincipal principal,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        return social.blockedUsers(principal.id(), page, size);
    }
}
