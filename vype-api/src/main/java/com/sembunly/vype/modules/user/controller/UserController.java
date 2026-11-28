package com.sembunly.vype.modules.user.controller;

import com.sembunly.vype.modules.auth.dto.AuthDtos;
import com.sembunly.vype.modules.social.dto.SocialDtos;
import com.sembunly.vype.modules.social.service.SocialService;
import com.sembunly.vype.modules.user.dto.UserDtos;
import com.sembunly.vype.modules.user.service.UserService;
import com.sembunly.vype.security.service.AuthPrincipal;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users")
public class UserController {
    private final UserService users;
    private final SocialService social;

    public UserController(UserService users, SocialService social) {
        this.users = users;
        this.social = social;
    }

    @GetMapping("/by-username/{username}")
    SocialDtos.PublicProfileResponse publicProfile(@PathVariable String username,
                                                   @AuthenticationPrincipal AuthPrincipal principal) {
        return social.profile(username, principal == null ? null : principal.id());
    }

    @GetMapping("/me")
    UserDtos.UserResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        return users.me(principal.id());
    }

    @PatchMapping("/me/profile")
    UserDtos.UserResponse updateProfile(@AuthenticationPrincipal AuthPrincipal principal,
                                        @Valid @RequestBody UserDtos.UpdateProfileRequest request) {
        return users.updateProfile(principal.id(), request);
    }

    @GetMapping("/me/settings")
    UserDtos.SettingsResponse settings(@AuthenticationPrincipal AuthPrincipal principal) {
        return users.getSettings(principal.id());
    }

    @PatchMapping("/me/settings")
    UserDtos.SettingsResponse updateSettings(@AuthenticationPrincipal AuthPrincipal principal,
                                             @Valid @RequestBody UserDtos.UpdateSettingsRequest request) {
        return users.updateSettings(principal.id(), request);
    }

    @PatchMapping("/me/account")
    UserDtos.UserResponse updateAccount(@AuthenticationPrincipal AuthPrincipal principal,
                                        @Valid @RequestBody UserDtos.UpdateAccountRequest request) {
        return users.updateAccount(principal.id(), request);
    }

    @PostMapping("/me/change-password")
    AuthDtos.MessageResponse changePassword(@AuthenticationPrincipal AuthPrincipal principal,
                                            @Valid @RequestBody UserDtos.ChangePasswordRequest request) {
        users.changePassword(principal.id(), request);
        return new AuthDtos.MessageResponse("Password changed successfully");
    }

    @DeleteMapping("/me")
    ResponseEntity<Void> delete(@AuthenticationPrincipal AuthPrincipal principal) {
        users.softDelete(principal.id());
        return ResponseEntity.noContent().build();
    }
}
