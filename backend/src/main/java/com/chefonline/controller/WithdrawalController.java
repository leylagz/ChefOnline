package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.withdrawal.WithdrawalRequest;
import com.chefonline.dto.withdrawal.WithdrawalResponse;
import com.chefonline.dto.verification.ReviewRequest;
import com.chefonline.service.WithdrawalService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @PostMapping("/withdrawals")
    public ApiResponse<WithdrawalResponse> create(
            Authentication authentication,
            @Valid @RequestBody WithdrawalRequest request) {

        return ApiResponse.success(
                "Withdrawal request received",
                withdrawalService.create(
                        authentication.getName(),
                        request)
        );
    }

    @GetMapping("/withdrawals")
    public ApiResponse<List<WithdrawalResponse>> getAll(
            Authentication authentication) {

        return ApiResponse.success(
                "Withdrawals retrieved",
                withdrawalService.getAll(
                        authentication.getName())
        );
    }

    @GetMapping("/withdrawals/{id}")
    public ApiResponse<WithdrawalResponse> getById(
            Authentication authentication,
            @PathVariable Long id) {

        return ApiResponse.success(
                "Withdrawal retrieved",
                withdrawalService.getById(
                        authentication.getName(), id)
        );
    }

    @GetMapping("/admin/withdrawals/pending")
    public ApiResponse<List<WithdrawalResponse>> getPending() {

        return ApiResponse.success(
                "Pending withdrawals retrieved",
                withdrawalService.getPending()
        );
    }

    @PostMapping("/admin/withdrawals/{id}/review")
    public ApiResponse<WithdrawalResponse> review(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {

        return ApiResponse.success(
                "Withdrawal reviewed successfully",
                withdrawalService.review(
                        authentication.getName(),
                        id,
                        request)
        );
    }
}
