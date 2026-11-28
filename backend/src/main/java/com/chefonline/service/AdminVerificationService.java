package com.chefonline.service;

import com.chefonline.dto.verification.AdminVerificationResponse;
import com.chefonline.dto.verification.ReviewRequest;
import com.chefonline.entity.CookingSession;
import com.chefonline.entity.Verification;
import com.chefonline.enums.CookingStatus;
import com.chefonline.repository.UserRepository;
import com.chefonline.repository.VerificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminVerificationService {

    private final VerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;

    @Transactional(readOnly = true)
    public List<Long> getPending() {

        return verificationRepository.findIdsByStatus(
                CookingStatus.PENDING_REVIEW,
                PageRequest.of(0, 50)
        );
    }

    @Transactional(readOnly = true)
    public AdminVerificationResponse getById(Long id) {

        return toResponse(findVerification(id));
    }

    @Transactional(readOnly = true)
    public ReviewImage getImage(Long id) {

        Verification verification =
                findVerification(id);

        return new ReviewImage(
                verification.getImageData(),
                verification.getImageMimeType()
        );
    }

    @Transactional
    public AdminVerificationResponse review(
            String adminEmail,
            Long id,
            ReviewRequest request) {

        String ownerEmail = verificationRepository
                .findOwnerEmail(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Verification not found"));

        if (adminEmail.equals(ownerEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot review your own submission");
        }

        userRepository.findByEmailForUpdate(ownerEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        Verification verification =
                findVerification(id);

        CookingSession session =
                verification.getSession();

        if (session.getStatus()
                != CookingStatus.PENDING_REVIEW) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Verification already reviewed");
        }

        if (Boolean.TRUE.equals(request.approved())) {

            walletService.creditReward(
                    ownerEmail,
                    verification.getId(),
                    session.getRecipe().getRewardUsd()
            );

            session.setStatus(CookingStatus.APPROVED);

        } else {

            session.setStatus(CookingStatus.REJECTED);
        }

        verification.setReviewedBy(adminEmail);
        verification.setReviewedAt(Instant.now());
        verification.setReviewReason(request.reason().strip());

        verificationRepository.saveAndFlush(verification);

        log.info("Verification {} reviewed with status {}",
                id, session.getStatus());

        return toResponse(verification);
    }

    private Verification findVerification(Long id) {

        return verificationRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Verification not found"));
    }

    private AdminVerificationResponse toResponse(
            Verification verification) {

        CookingSession session =
                verification.getSession();

        return new AdminVerificationResponse(
                verification.getId(),
                session.getId(),
                session.getRecipe().getUser().getEmail(),
                session.getRecipe().getRecipeData().title(),
                verification.isAiMatches(),
                verification.getAiReason(),
                session.getStatus(),
                session.getRecipe().getRewardUsd(),
                verification.getReviewedBy(),
                verification.getReviewedAt(),
                verification.getReviewReason()
        );
    }

    public record ReviewImage(
            byte[] data,
            String mimeType
    ) {
    }
}
