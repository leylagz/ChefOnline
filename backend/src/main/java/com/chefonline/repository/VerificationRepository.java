package com.chefonline.repository;

import com.chefonline.entity.Verification;
import com.chefonline.enums.CookingStatus;
import com.chefonline.dto.verification.VerificationResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VerificationRepository
        extends JpaRepository<Verification, Long> {

    @Query("""
            SELECT new com.chefonline.dto.verification.VerificationResponse(
                v.id,
                v.session.id,
                v.aiMatches,
                v.aiReason,
                v.session.status,
                v.createdAt)
            FROM Verification v
            WHERE v.session.id = :sessionId
                AND v.session.recipe.user.email = :email
            """)
    Optional<VerificationResponse> findResponseBySession(
            @Param("sessionId") Long sessionId,
            @Param("email") String email);

    boolean existsByImageHash(String imageHash);

    boolean existsBySession_Id(Long sessionId);

    Optional<Verification>
    findByIdAndSession_Recipe_User_Email(
            Long id, String email);

    @Query("""
            SELECT v.session.recipe.user.email
            FROM Verification v
            WHERE v.id = :id
            """)
    Optional<String> findOwnerEmail(
            @Param("id") Long id);

    @Query("""
            SELECT v.id FROM Verification v
            WHERE v.session.status = :status
            ORDER BY v.id ASC
            """)
    List<Long> findIdsByStatus(
            @Param("status") CookingStatus status,
            Pageable pageable);
}