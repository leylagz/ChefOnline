package com.chefonline.service;

import com.chefonline.dto.withdrawal.WithdrawalRequest;
import com.chefonline.dto.withdrawal.WithdrawalResponse;
import com.chefonline.dto.verification.ReviewRequest;
import com.chefonline.entity.*;
import com.chefonline.enums.WithdrawalStatus;
import com.chefonline.enums.WalletTransactionType;
import com.chefonline.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WithdrawalService {

    private static final BigDecimal MIN_BALANCE =
            new BigDecimal("30.00");

    private final WithdrawalRepository withdrawalRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional
    public WithdrawalResponse create(
            String email,
            WithdrawalRequest request) {

        User user = lockUser(email);

        var existing = withdrawalRepository
                .findByUser_EmailAndRequestKey(
                        email, request.requestKey());

        if (existing.isPresent()) {

            if (existing.get().getAmount()
                    .compareTo(request.amount()) != 0
                    || !Objects.equals(
                    existing.get().getCardHolder(),
                    request.cardHolder().strip())
                    || !Objects.equals(
                    existing.get().getCardAccount(),
                    request.cardAccount())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Request key already used");
            }

            return toResponse(existing.get());
        }

        Wallet wallet = walletRepository
                .findByUser_Email(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Balance must be greater than 30 USD"));

        if (wallet.getBalance()
                .compareTo(MIN_BALANCE) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Balance must be greater than 30 USD");
        }

        BigDecimal amount = request.amount();

        if (amount == null || amount.signum() <= 0
                || amount.scale() > 2) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid withdrawal amount");
        }

        if (wallet.getBalance().compareTo(amount) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient balance");
        }

        wallet.setBalance(
                wallet.getBalance().subtract(amount));

        wallet.setReservedBalance(
                wallet.getReservedBalance().add(amount));

        Withdrawal withdrawal = new Withdrawal();

        withdrawal.setUser(user);
        withdrawal.setAmount(amount);
        withdrawal.setCardHolder(
                request.cardHolder().strip());

        withdrawal.setCardAccount(
                request.cardAccount());
        withdrawal.setRequestKey(request.requestKey());
        withdrawal.setStatus(WithdrawalStatus.PENDING);

        Withdrawal saved =
                withdrawalRepository.saveAndFlush(withdrawal);

        recordTransaction(
                wallet,
                WalletTransactionType.WITHDRAWAL_RESERVE,
                amount,
                saved.getId()
        );

        log.info("Withdrawal {} created", saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getAll(String email) {

        return withdrawalRepository
                .findTop50ByUser_EmailOrderByIdDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WithdrawalResponse getById(
            String email, Long id) {

        return withdrawalRepository
                .findByIdAndUser_Email(id, email)
                .map(this::toResponse)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Withdrawal not found"));
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getPending() {

        return withdrawalRepository
                .findTop50ByStatusOrderByIdAsc(
                        WithdrawalStatus.PENDING)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public WithdrawalResponse review(
            String adminEmail,
            Long id,
            ReviewRequest request) {

        String ownerEmail = withdrawalRepository
                .findOwnerEmail(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Withdrawal not found"));

        if (adminEmail.equals(ownerEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot review your own withdrawal");
        }

        lockUser(ownerEmail);

        Withdrawal withdrawal = withdrawalRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Withdrawal not found"));

        if (withdrawal.getStatus()
                != WithdrawalStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Withdrawal already reviewed");
        }

        Wallet wallet = walletRepository
                .findByUser_Email(ownerEmail)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Wallet not found"));

        BigDecimal amount = withdrawal.getAmount();

        if (wallet.getReservedBalance()
                .compareTo(amount) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid reserved balance");
        }

        wallet.setReservedBalance(
                wallet.getReservedBalance()
                        .subtract(amount));

        if (Boolean.TRUE.equals(request.approved())) {

            withdrawal.setStatus(
                    WithdrawalStatus.PAID);

            recordTransaction(
                    wallet,
                    WalletTransactionType.WITHDRAWAL_PAID,
                    amount,
                    id
            );

        } else {

            wallet.setBalance(
                    wallet.getBalance().add(amount));

            withdrawal.setStatus(
                    WithdrawalStatus.REJECTED);

            recordTransaction(
                    wallet,
                    WalletTransactionType.WITHDRAWAL_REFUND,
                    amount,
                    id
            );
        }

        withdrawal.setReviewedBy(adminEmail);
        withdrawal.setReviewedAt(Instant.now());
        withdrawal.setReviewReason(
                request.reason().strip());

        withdrawalRepository.saveAndFlush(withdrawal);

        log.info("Withdrawal {} reviewed: {}",
                id, withdrawal.getStatus());

        return toResponse(withdrawal);
    }

    private User lockUser(String email) {

        return userRepository
                .findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));
    }

    private void recordTransaction(
            Wallet wallet,
            WalletTransactionType type,
            BigDecimal amount,
            Long referenceId) {

        WalletTransaction transaction =
                new WalletTransaction();

        transaction.setWallet(wallet);
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setReferenceId(referenceId);

        transactionRepository.saveAndFlush(transaction);
    }

    private WithdrawalResponse toResponse(
            Withdrawal withdrawal) {

        return new WithdrawalResponse(
                withdrawal.getId(),
                withdrawal.getUser().getEmail(),
                withdrawal.getAmount(),
                withdrawal.getRequestKey(),
                withdrawal.getCardHolder(),
                withdrawal.getCardAccount(),
                withdrawal.getStatus(),
                "MOCK_PAYMENT",
                withdrawal.getReviewedBy(),
                withdrawal.getReviewReason(),
                withdrawal.getReviewedAt(),
                withdrawal.getCreatedAt()
        );
    }
}
