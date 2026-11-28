package com.chefonline.repository;

import com.chefonline.entity.Withdrawal;
import com.chefonline.enums.WithdrawalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WithdrawalRepository
        extends JpaRepository<Withdrawal, Long> {

    Optional<Withdrawal>
    findByUser_EmailAndRequestKey(
            String email, UUID requestKey);

    Optional<Withdrawal> findByIdAndUser_Email(
            Long id, String email);

    List<Withdrawal>
    findTop50ByUser_EmailOrderByIdDesc(String email);

    List<Withdrawal>
    findTop50ByStatusOrderByIdAsc(
            WithdrawalStatus status);

    @Query("""
            SELECT w.user.email
            FROM Withdrawal w
            WHERE w.id = :id
            """)
    Optional<String> findOwnerEmail(
            @Param("id") Long id);
}
