package com.chefonline.service;

import com.chefonline.entity.User;
import com.chefonline.entity.Wallet;
import com.chefonline.entity.WalletTransaction;
import com.chefonline.enums.WalletTransactionType;
import com.chefonline.repository.UserRepository;
import com.chefonline.repository.WalletRepository;
import com.chefonline.repository.WalletTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WalletService walletService;

    private static final String EMAIL =
            "test@example.com";

    @Test
    void shouldReturnZeroForNewWallet() {

        when(walletRepository.findByUser_Email(EMAIL))
                .thenReturn(Optional.empty());

        var response = walletService.getBalance(EMAIL);

        assertEquals(
                0, response.balance().signum());

        assertEquals(
                0, response.reservedBalance().signum());

        assertEquals("USD", response.currency());
    }

    @Test
    void shouldCreditReward() {

        User user = new User();
        user.setEmail(EMAIL);

        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("1.00"));

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(user));

        when(walletRepository.findByUser_Email(EMAIL))
                .thenReturn(Optional.of(wallet));

        walletService.creditReward(
                EMAIL, 1L, new BigDecimal("0.20"));

        assertEquals(
                new BigDecimal("1.20"),
                wallet.getBalance());

        verify(transactionRepository)
                .saveAndFlush(any(WalletTransaction.class));
    }

    @Test
    void shouldRejectDuplicateReward() {

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(new User()));

        when(transactionRepository
                .existsByTypeAndReferenceId(
                        WalletTransactionType.REWARD, 1L))
                .thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> walletService.creditReward(
                                EMAIL,
                                1L,
                                new BigDecimal("0.20"))
                );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode());

        verifyNoInteractions(walletRepository);
    }
}
