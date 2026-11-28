package com.chefonline.service;

import com.chefonline.dto.withdrawal.WithdrawalRequest;
import com.chefonline.dto.verification.ReviewRequest;
import com.chefonline.entity.User;
import com.chefonline.entity.Wallet;
import com.chefonline.entity.Withdrawal;
import com.chefonline.entity.WalletTransaction;
import com.chefonline.enums.WithdrawalStatus;
import com.chefonline.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WithdrawalServiceTest {

    @Mock
    private WithdrawalRepository withdrawalRepository;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private WithdrawalService withdrawalService;

    private User user;
    private Wallet wallet;

    private static final String EMAIL =
            "test@example.com";

    private static final String ADMIN =
            "admin@chefonline.com";

    @BeforeEach
    void setUp() {

        user = new User();
        user.setEmail(EMAIL);

        wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("35.00"));
        wallet.setReservedBalance(new BigDecimal("0.00"));
    }

    @Test
    void shouldRejectBalanceEqualToThirty() {

        wallet.setBalance(new BigDecimal("30.00"));

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(user));

        when(walletRepository.findByUser_Email(EMAIL))
                .thenReturn(Optional.of(wallet));

        var request = new WithdrawalRequest(
                new BigDecimal("10.00"),
                UUID.randomUUID(),
                "Test User",
                "DEMO-12345678");

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> withdrawalService.create(
                        EMAIL, request));

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        assertEquals(
                "Balance must be greater than 30 USD",
                exception.getReason());
    }

    @Test
    void shouldReserveWithdrawalAmount() {

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(user));

        when(walletRepository.findByUser_Email(EMAIL))
                .thenReturn(Optional.of(wallet));

        when(withdrawalRepository.saveAndFlush(
                any(Withdrawal.class)))
                .thenAnswer(invocation -> {

                    Withdrawal withdrawal =
                            invocation.getArgument(0);

                    withdrawal.setId(1L);

                    return withdrawal;
                });

        var request = new WithdrawalRequest(
                new BigDecimal("10.00"),
                UUID.randomUUID(),
                "Test User",
                "DEMO-12345678");

        var response = withdrawalService.create(
                EMAIL, request);
        assertEquals("Test User", response.cardHolder());

        assertEquals("DEMO-12345678", response.cardAccount());

        assertEquals(
                WithdrawalStatus.PENDING,
                response.status());

        assertEquals(
                new BigDecimal("25.00"),
                wallet.getBalance());

        assertEquals(
                new BigDecimal("10.00"),
                wallet.getReservedBalance());

        verify(transactionRepository)
                .saveAndFlush(any(WalletTransaction.class));
    }

    @Test
    void shouldNotChargeDuplicateRequest() {

        UUID key = UUID.randomUUID();

        Withdrawal existing = new Withdrawal();

        existing.setId(1L);
        existing.setUser(user);
        existing.setRequestKey(key);
        existing.setAmount(new BigDecimal("10.00"));
        existing.setCardHolder("Test User");
        existing.setCardAccount("DEMO-12345678");
        existing.setStatus(WithdrawalStatus.PENDING);

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(user));

        when(withdrawalRepository
                .findByUser_EmailAndRequestKey(EMAIL, key))
                .thenReturn(Optional.of(existing));

        var response = withdrawalService.create(
                EMAIL,
                new WithdrawalRequest(
                        new BigDecimal("10.00"),
                        key,
                        "Test User",
                        "DEMO-12345678"));

        assertEquals(1L, response.id());

        verifyNoInteractions(
                walletRepository,
                transactionRepository);
    }

    @Test
    void shouldRefundRejectedWithdrawal() {

        prepareReview();

        var response = withdrawalService.review(
                ADMIN,
                1L,
                new ReviewRequest(false, "Test rejection")
        );

        assertEquals(
                WithdrawalStatus.REJECTED,
                response.status());

        assertEquals(
                new BigDecimal("35.00"),
                wallet.getBalance());

        assertEquals(
                0,
                wallet.getReservedBalance().signum());
    }

    @Test
    void shouldCompleteApprovedWithdrawal() {

        prepareReview();

        var response = withdrawalService.review(
                ADMIN,
                1L,
                new ReviewRequest(true, "Test approval")
        );

        assertEquals(
                WithdrawalStatus.PAID,
                response.status());

        assertEquals(
                new BigDecimal("25.00"),
                wallet.getBalance());

        assertEquals(
                0,
                wallet.getReservedBalance().signum());
    }

    private void prepareReview() {

        wallet.setBalance(new BigDecimal("25.00"));
        wallet.setReservedBalance(new BigDecimal("10.00"));

        Withdrawal withdrawal = new Withdrawal();

        withdrawal.setId(1L);
        withdrawal.setUser(user);
        withdrawal.setAmount(new BigDecimal("10.00"));
        withdrawal.setCardHolder("Test User");
        withdrawal.setCardAccount("DEMO-12345678");
        withdrawal.setStatus(WithdrawalStatus.PENDING);

        when(withdrawalRepository.findOwnerEmail(1L))
                .thenReturn(Optional.of(EMAIL));

        when(userRepository.findByEmailForUpdate(EMAIL))
                .thenReturn(Optional.of(user));

        when(withdrawalRepository.findById(1L))
                .thenReturn(Optional.of(withdrawal));

        when(walletRepository.findByUser_Email(EMAIL))
                .thenReturn(Optional.of(wallet));
    }
}
