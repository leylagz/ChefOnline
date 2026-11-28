package com.chefonline.dto.verification;

import jakarta.validation.constraints.*;

public record ReviewRequest(

        @NotNull
        Boolean approved,

        @NotBlank
        @Size(max = 1000)
        String reason

) {
}
