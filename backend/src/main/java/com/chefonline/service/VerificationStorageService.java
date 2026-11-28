package com.chefonline.service;

import com.chefonline.dto.verification.VerificationResponse;
import com.chefonline.entity.CookingSession;
import com.chefonline.entity.Verification;
import com.chefonline.enums.CookingStatus;
import com.chefonline.repository.CookingRepository;
import com.chefonline.repository.UserRepository;
import com.chefonline.repository.VerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class VerificationStorageService {

    private final VerificationRepository verificationRepository;
    private final CookingRepository cookingRepository;
    private final UserRepository userRepository;

    @Transactional
    public VerificationResponse save(
            String email,
            Long sessionId,
            byte[] image,
            String mimeType,
            String hash,
            boolean matches,
            String reason) {

        userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        CookingSession session = cookingRepository
                .findByIdAndRecipe_User_Email(sessionId, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Cooking session not found"));

        if (session.getStatus() != CookingStatus.STARTED
                || verificationRepository
                .existsBySession_Id(sessionId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Session already submitted");
        }

        if (verificationRepository.existsByImageHash(hash)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Image already used");
        }

        Verification verification = new Verification();

        verification.setSession(session);
        verification.setImageData(image);
        verification.setImageMimeType(mimeType);
        verification.setImageHash(hash);
        verification.setAiMatches(matches);
        verification.setAiReason(reason);

        session.setStatus(CookingStatus.PENDING_REVIEW);

        Verification saved =
                verificationRepository.saveAndFlush(verification);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public VerificationResponse getBySession(
            String email, Long sessionId) {

        return verificationRepository
                .findResponseBySession(sessionId, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Verification not found"));
    }

    @Transactional(readOnly = true)
    public VerificationResponse getById(
            String email, Long id) {

        Verification verification = verificationRepository
                .findByIdAndSession_Recipe_User_Email(id, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Verification not found"));

        return toResponse(verification);
    }

    private VerificationResponse toResponse(
            Verification verification) {

        return new VerificationResponse(
                verification.getId(),
                verification.getSession().getId(),
                verification.isAiMatches(),
                verification.getAiReason(),
                verification.getSession().getStatus(),
                verification.getCreatedAt()
        );
    }
}
