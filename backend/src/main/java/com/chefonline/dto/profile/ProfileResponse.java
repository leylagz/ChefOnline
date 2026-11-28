package com.chefonline.dto.profile;

import com.chefonline.enums.Role;
import java.time.Instant;

public record ProfileResponse(
        Long userId,
        String fullName,
        String email,
        Role role,
        Instant createdAt
) {
}
