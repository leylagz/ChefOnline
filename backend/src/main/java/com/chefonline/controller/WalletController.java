package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.wallet.WalletResponse;
import com.chefonline.dto.wallet.WalletTransactionResponse;
import com.chefonline.service.WalletService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/balance")
    public ApiResponse<WalletResponse> getBalance(
            Authentication authentication) {

        return ApiResponse.success(
                "Wallet balance retrieved",
                walletService.getBalance(
                        authentication.getName())
        );
    }

    @GetMapping("/transactions")
    public ApiResponse<List<WalletTransactionResponse>>
    getTransactions(Authentication authentication) {

        return ApiResponse.success(
                "Transactions retrieved",
                walletService.getTransactions(
                        authentication.getName())
        );
    }
}
