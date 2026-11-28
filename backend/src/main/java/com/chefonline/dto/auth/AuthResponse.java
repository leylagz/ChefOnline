package com.chefonline.dto.auth;

import com.chefonline.enums.Role;

public record AuthResponse(
        Long userId,
        String fullName,
        String email,
        Role role,
        String token
) {
}
