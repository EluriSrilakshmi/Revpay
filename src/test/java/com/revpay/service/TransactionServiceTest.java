package com.revpay.service;

import com.revpay.dao.ITransactionDao;
import com.revpay.dao.IUserDao;
import com.revpay.dao.IWalletDao;
import com.revpay.enums.TransactionStatus;
import com.revpay.enums.TransactionType;
import com.revpay.exception.InsufficientBalanceException;
import com.revpay.model.Transaction;
import com.revpay.model.Wallet;
import com.revpay.service.impl.TransactionServiceImpl;
import com.revpay.util.DBUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {

    @Mock
    private ITransactionDao transactionDao;

    @Mock
    private IWalletDao walletDao;

    @Mock
    private IUserDao userDao;

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTransactionsByUserId() {
        Long userId = 1L;
        List<Transaction> expectedTransactions = new ArrayList<>();
        expectedTransactions.add(new Transaction());

        when(transactionDao.findByUserId(userId)).thenReturn(expectedTransactions);

        List<Transaction> actualTransactions = transactionService.getTransactionsByUserId(userId);

        assertEquals(expectedTransactions, actualTransactions);
        verify(transactionDao).findByUserId(userId);
    }

    @Test
    void testTransferMoney_Success() throws SQLException, InsufficientBalanceException {
        // This test is complex because TransactionServiceImpl uses
        // DBUtil.getConnection()
        // and manual JDBC operations. We mock the static DBUtil and the JDBC flow.

        Long fromUserId = 1L;
        Long toUserId = 2L;
        BigDecimal amount = new BigDecimal("100.00");
        String description = "Test Transfer";

        Wallet senderWallet = new Wallet();
        senderWallet.setWalletId(10L);
        senderWallet.setUserId(fromUserId);
        senderWallet.setBalance(new BigDecimal("500.00"));

        Wallet receiverWallet = new Wallet();
        receiverWallet.setWalletId(20L);
        receiverWallet.setUserId(toUserId);
        receiverWallet.setBalance(new BigDecimal("200.00"));

        try (MockedStatic<DBUtil> mockedDbUtil = mockStatic(DBUtil.class)) {
            mockedDbUtil.when(DBUtil::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockConnection.prepareStatement(anyString(), any(String[].class))).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // Mocking internal findWalletWithLock behavior
            // We need to return the sender wallet first, then the receiver wallet
            when(mockResultSet.next()).thenReturn(true, true, true); // Sender, then Receiver, then GeneratedKeys
            when(mockResultSet.getLong("wallet_id")).thenReturn(10L, 20L);
            when(mockResultSet.getLong("user_id")).thenReturn(fromUserId, toUserId);
            when(mockResultSet.getBigDecimal("balance")).thenReturn(new BigDecimal("500.00"), new BigDecimal("200.00"));
            when(mockResultSet.getInt("is_active")).thenReturn(1, 1);

            // Mocking saveTransaction generated keys
            when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(true);
            when(mockResultSet.getLong(1)).thenReturn(1001L);

            // Mock resolution of recipient
            com.revpay.model.User recipient = new com.revpay.model.User();
            recipient.setUserId(toUserId);
            when(userDao.findByEmailOrPhone("recipient@example.com")).thenReturn(recipient);

            Transaction result = transactionService.transferMoney(fromUserId, "recipient@example.com", amount,
                    description);

            assertNotNull(result);
            assertEquals(fromUserId, result.getFromUserId());
            assertEquals(toUserId, result.getToUserId());
            assertEquals(amount, result.getAmount());
            assertEquals(TransactionType.TRANSFER, result.getType());
            assertEquals(TransactionStatus.COMPLETED, result.getStatus());

            verify(mockConnection).setAutoCommit(false);
            verify(mockConnection).commit();
            verify(mockConnection).close();
        }
    }

    @Test
    void testTransferMoney_InsufficientBalance() throws SQLException {
        Long fromUserId = 1L;
        Long toUserId = 2L;
        BigDecimal amount = new BigDecimal("1000.00");

        try (MockedStatic<DBUtil> mockedDbUtil = mockStatic(DBUtil.class)) {
            mockedDbUtil.when(DBUtil::getConnection).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true);
            when(mockResultSet.getBigDecimal("balance")).thenReturn(new BigDecimal("500.00"));

            // Mock resolution of recipient
            com.revpay.model.User recipient = new com.revpay.model.User();
            recipient.setUserId(toUserId);
            when(userDao.findByEmailOrPhone("recipient@example.com")).thenReturn(recipient);

            assertThrows(InsufficientBalanceException.class, () -> {
                transactionService.transferMoney(fromUserId, "recipient@example.com", amount, "Fail test");
            });

            verify(mockConnection).rollback();
        }
    }
}
