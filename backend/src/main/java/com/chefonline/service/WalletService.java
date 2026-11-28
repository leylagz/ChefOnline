package com.chefonline.service;

import com.chefonline.dto.wallet.WalletResponse;
import com.chefonline.dto.wallet.WalletTransactionResponse;
import com.chefonline.entity.User;
import com.chefonline.entity.Wallet;
import com.chefonline.entity.WalletTransaction;
import com.chefonline.enums.WalletTransactionType;
import com.chefonline.repository.UserRepository;
import com.chefonline.repository.WalletRepository;
import com.chefonline.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public WalletResponse getBalance(String email) {

        return walletRepository.findByUser_Email(email)
                .map(wallet -> new WalletResponse(
                        wallet.getBalance(),
                        wallet.getReservedBalance(),
                        "USD"
                ))
                .orElseGet(() -> new WalletResponse(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        "USD"
                ));
    }

    @Transactional(readOnly = true)
    public List<WalletTransactionResponse>
    getTransactions(String email) {

        return transactionRepository
                .findTop50ByWallet_User_EmailOrderByIdDesc(email)
                .stream()
                .map(transaction ->
                        new WalletTransactionResponse(
                                transaction.getId(),
                                transaction.getType(),
                                transaction.getAmount(),
                                transaction.getReferenceId(),
                                transaction.getCreatedAt()
                        ))
                .toList();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void creditReward(
            String email,
            Long verificationId,
            BigDecimal amount) {

        User user = userRepository
                .findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"));

        if (amount == null || amount.signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid reward amount");
        }

        if (transactionRepository
                .existsByTypeAndReferenceId(
                        WalletTransactionType.REWARD,
                        verificationId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reward already credited");
        }

        Wallet wallet = walletRepository
                .findByUser_Email(email)
                .orElseGet(() -> {

                    Wallet newWallet = new Wallet();

                    newWallet.setUser(user);

                    return walletRepository.save(newWallet);
                });

        wallet.setBalance(
                wallet.getBalance().add(amount));

        walletRepository.save(wallet);

        WalletTransaction transaction =
                new WalletTransaction();

        transaction.setWallet(wallet);
        transaction.setType(
                WalletTransactionType.REWARD);

        transaction.setAmount(amount);
        transaction.setReferenceId(verificationId);

        transactionRepository.saveAndFlush(transaction);

        log.info("Reward credited for verification {}",
                verificationId);
    }
}
