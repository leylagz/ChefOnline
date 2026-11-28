package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.profile.ProfileResponse;
import com.chefonline.dto.profile.UpdateProfileRequest;
import com.chefonline.dto.profile.ChangePasswordRequest;
import com.chefonline.service.ProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ApiResponse<ProfileResponse> getProfile(
            Authentication authentication) {

        return ApiResponse.success(
                "Profile retrieved successfully",
                profileService.getProfile(
                        authentication.getName())
        );
    }

    @PutMapping
    public ApiResponse<ProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        return ApiResponse.success(
                "Profile updated successfully",
                profileService.updateProfile(
                        authentication.getName(),
                        request)
        );
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        profileService.changePassword(
                authentication.getName(),
                request);

        return ApiResponse.success(
                "Password changed successfully",
                null
        );
    }
}
