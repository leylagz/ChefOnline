package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.verification.VerificationResponse;
import com.chefonline.service.VerificationService;
import com.chefonline.service.VerificationStorageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.chefonline.enums.Language;

@RestController
@RequestMapping("/api/verification")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class VerificationController {

    private final VerificationService verificationService;
    private final VerificationStorageService storageService;

    @PostMapping(
            value = "/submit/{sessionId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ApiResponse<VerificationResponse> submit(
            Authentication authentication,
            @PathVariable Long sessionId,
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "AZ")
            Language language) {

        return ApiResponse.success(
                "Image submitted for review",
                verificationService.submit(
                        authentication.getName(),
                        sessionId,
                        file,
                        language)
        );
    }

    @GetMapping("/session/{sessionId}")
    public ApiResponse<VerificationResponse> getBySession(
            Authentication authentication,
            @PathVariable Long sessionId) {

        return ApiResponse.success(
                "Verification retrieved",
                storageService.getBySession(
                        authentication.getName(),
                        sessionId)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<VerificationResponse> getById(
            Authentication authentication,
            @PathVariable Long id) {

        return ApiResponse.success(
                "Verification retrieved",
                storageService.getById(
                        authentication.getName(), id)
        );
    }
}