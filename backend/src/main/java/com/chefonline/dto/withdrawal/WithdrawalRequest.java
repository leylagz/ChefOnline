package com.chefonline.dto.withdrawal;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record WithdrawalRequest(

        @NotNull
        @Positive
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotNull
        UUID requestKey,

        @NotBlank
        @Size(max = 100)
        String cardHolder,

        @NotBlank
        @Pattern(
                regexp = "DEMO-[0-9]{8}",
                message = "Use a demo account like DEMO-12345678"
        )
        String cardAccount

) {
}