package com.chefonline.repository;

import com.chefonline.entity.WalletTransaction;
import com.chefonline.enums.WalletTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, Long> {

    List<WalletTransaction>
    findTop50ByWallet_User_EmailOrderByIdDesc(String email);

    boolean existsByTypeAndReferenceId(
            WalletTransactionType type,
            Long referenceId);
}
