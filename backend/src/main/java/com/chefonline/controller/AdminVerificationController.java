package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.verification.AdminVerificationResponse;
import com.chefonline.dto.verification.ReviewRequest;
import com.chefonline.service.AdminVerificationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/verifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class AdminVerificationController {

    private final AdminVerificationService adminService;

    @GetMapping("/pending")
    public ApiResponse<List<Long>> getPending() {

        return ApiResponse.success(
                "Pending verifications retrieved",
                adminService.getPending()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminVerificationResponse> getById(
            @PathVariable Long id) {

        return ApiResponse.success(
                "Verification retrieved",
                adminService.getById(id)
        );
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(
            @PathVariable Long id) {

        var image = adminService.getImage(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        image.mimeType()))
                .cacheControl(CacheControl.noStore())
                .body(image.data());
    }

    @PostMapping("/{id}/review")
    public ApiResponse<AdminVerificationResponse> review(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {

        return ApiResponse.success(
                "Verification reviewed successfully",
                adminService.review(
                        authentication.getName(),
                        id,
                        request)
        );
    }
}
