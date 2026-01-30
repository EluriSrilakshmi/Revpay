package com.revpay.service;

import com.revpay.dao.IWalletDao;
import com.revpay.exception.InsufficientBalanceException;
import com.revpay.exception.ResourceNotFoundException;
import com.revpay.model.Wallet;
import com.revpay.service.impl.WalletServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WalletServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private IWalletDao walletDao;

    private WalletServiceImpl walletService;

    @BeforeEach
    void setUp() throws Exception {
        walletService = new WalletServiceImpl();
        Field daoField = WalletServiceImpl.class.getDeclaredField("walletDao");
        daoField.setAccessible(true);
        daoField.set(walletService, walletDao);
    }

    // ==================== createWallet Tests ====================

    @Test
    @DisplayName("createWallet - Success with defaults")
    void createWallet_Success() {
        Wallet wallet = new Wallet();
        wallet.setUserId(1L);

        doNothing().when(walletDao).save(any(Wallet.class));

        assertDoesNotThrow(() -> walletService.createWallet(wallet));
        assertEquals(BigDecimal.ZERO, wallet.getBalance());
        assertEquals("USD", wallet.getCurrency());
        assertTrue(wallet.isActive());
        verify(walletDao, times(1)).save(wallet);
    }

    @Test
    @DisplayName("createWallet - Null wallet throws exception")
    void createWallet_NullWallet_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> walletService.createWallet(null));
    }

    @Test
    @DisplayName("createWallet - Missing userId throws exception")
    void createWallet_MissingUserId_ThrowsException() {
        Wallet wallet = new Wallet();
        // userId is null
        assertThrows(IllegalArgumentException.class, () -> walletService.createWallet(wallet));
    }

    // ==================== getWalletByUserId Tests ====================

    @Test
    @DisplayName("getWalletByUserId - Success")
    void getWalletByUserId_Success() {
        Wallet expected = createTestWallet(1L, 1L, new BigDecimal("100.00"));
        when(walletDao.findByUserId(1L)).thenReturn(expected);

        Wallet result = walletService.getWalletByUserId(1L);

        assertNotNull(result);
        assertEquals(new BigDecimal("100.00"), result.getBalance());
    }

    // ==================== addMoney Tests ====================

    @Test
    @DisplayName("addMoney - Success")
    void addMoney_Success() {
        Wallet wallet = createTestWallet(1L, 1L, new BigDecimal("100.00"));
        when(walletDao.findByUserId(1L)).thenReturn(wallet);
        doNothing().when(walletDao).updateBalance(eq(1L), any(BigDecimal.class));

        walletService.addMoney(1L, new BigDecimal("50.00"));

        verify(walletDao, times(1)).updateBalance(1L, new BigDecimal("150.00"));
    }

    @Test
    @DisplayName("addMoney - Zero amount throws exception")
    void addMoney_ZeroAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.addMoney(1L, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("addMoney - Negative amount throws exception")
    void addMoney_NegativeAmount_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.addMoney(1L, new BigDecimal("-50.00")));
    }

    @Test
    @DisplayName("addMoney - Wallet not found throws exception")
    void addMoney_WalletNotFound_ThrowsException() {
        when(walletDao.findByUserId(999L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class,
                () -> walletService.addMoney(999L, new BigDecimal("50.00")));
    }

    // ==================== withdrawMoney Tests ====================

    @Test
    @DisplayName("withdrawMoney - Success")
    void withdrawMoney_Success() throws InsufficientBalanceException {
        Wallet wallet = createTestWallet(1L, 1L, new BigDecimal("100.00"));
        when(walletDao.findByUserId(1L)).thenReturn(wallet);
        doNothing().when(walletDao).updateBalance(eq(1L), any(BigDecimal.class));

        walletService.withdrawMoney(1L, new BigDecimal("30.00"));

        verify(walletDao, times(1)).updateBalance(1L, new BigDecimal("70.00"));
    }

    @Test
    @DisplayName("withdrawMoney - Insufficient balance throws exception")
    void withdrawMoney_InsufficientBalance_ThrowsException() {
        Wallet wallet = createTestWallet(1L, 1L, new BigDecimal("50.00"));
        when(walletDao.findByUserId(1L)).thenReturn(wallet);

        InsufficientBalanceException exception = assertThrows(
                InsufficientBalanceException.class,
                () -> walletService.withdrawMoney(1L, new BigDecimal("100.00")));
        assertTrue(exception.getMessage().contains("Insufficient balance"));
    }

    @Test
    @DisplayName("withdrawMoney - Exact balance succeeds")
    void withdrawMoney_ExactBalance_Success() throws InsufficientBalanceException {
        Wallet wallet = createTestWallet(1L, 1L, new BigDecimal("100.00"));
        when(walletDao.findByUserId(1L)).thenReturn(wallet);
        doNothing().when(walletDao).updateBalance(eq(1L), any(BigDecimal.class));

        walletService.withdrawMoney(1L, new BigDecimal("100.00"));

        verify(walletDao, times(1)).updateBalance(1L, BigDecimal.ZERO);
    }

    // ==================== Helper Methods ====================

    private Wallet createTestWallet(Long walletId, Long userId, BigDecimal balance) {
        Wallet wallet = new Wallet();
        wallet.setWalletId(walletId);
        wallet.setUserId(userId);
        wallet.setBalance(balance);
        wallet.setCurrency("USD");
        wallet.setActive(true);
        return wallet;
    }
}
