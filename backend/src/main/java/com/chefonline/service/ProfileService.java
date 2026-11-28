package com.chefonline.service;

import com.chefonline.dto.profile.ChangePasswordRequest;
import com.chefonline.dto.profile.ProfileResponse;
import com.chefonline.dto.profile.UpdateProfileRequest;
import com.chefonline.entity.User;
import com.chefonline.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        return toResponse(user);
    }

    @Transactional
    public ProfileResponse updateProfile(
            String email,
            UpdateProfileRequest request) {

        User user = getUserForUpdate(email);

        user.setFullName(request.fullName().trim());

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequest request) {

        User user = getUserForUpdate(email);

        if (request.currentPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72
                || request.newPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long");
        }

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect");
        }

        if (!request.newPassword()
                .equals(request.confirmPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New passwords do not match");
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different");
        }

        user.setPasswordHash(
                passwordEncoder.encode(
                        request.newPassword()));

        userRepository.save(user);
    }

    private User getUserForUpdate(String email) {

        return userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));
    }

    private ProfileResponse toResponse(User user) {

        return new ProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}