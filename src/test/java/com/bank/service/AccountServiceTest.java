package com.bank.service;

import com.bank.dto.AccountTransferRequest;
import com.bank.entity.Account;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void transfer_ShouldMoveMoneyBetweenAccounts() {

        Account from = new Account();
        from.setAccountNumber("ACC1");
        from.setBalance(BigDecimal.valueOf(1000));

        Account to = new Account();
        to.setAccountNumber("ACC2");
        to.setBalance(BigDecimal.valueOf(500));

        AccountTransferRequest request =
                new AccountTransferRequest();

        request.setFromAccount("ACC1");
        request.setToAccount("ACC2");
        request.setAmount(BigDecimal.valueOf(300));

        when(accountRepository.findByAccountNumber("ACC1"))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByAccountNumber("ACC2"))
                .thenReturn(Optional.of(to));

        accountService.transfer(request);

        assertEquals(
                BigDecimal.valueOf(700),
                from.getBalance()
        );

        assertEquals(
                BigDecimal.valueOf(800),
                to.getBalance()
        );

        verify(accountRepository, times(2))
                .save(any(Account.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenBalanceIsNotEnough() {

        Account from = new Account();
        from.setBalance(BigDecimal.valueOf(100));

        Account to = new Account();
        to.setBalance(BigDecimal.valueOf(500));

        AccountTransferRequest request =
                new AccountTransferRequest();

        request.setFromAccount("ACC1");
        request.setToAccount("ACC2");
        request.setAmount(BigDecimal.valueOf(300));

        when(accountRepository.findByAccountNumber("ACC1"))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByAccountNumber("ACC2"))
                .thenReturn(Optional.of(to));

        assertThrows(
                InsufficientFundsException.class,
                () -> accountService.transfer(request)
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenSenderNotFound() {

        AccountTransferRequest request =
                new AccountTransferRequest();

        request.setFromAccount("ACC1");
        request.setToAccount("ACC2");
        request.setAmount(BigDecimal.valueOf(100));

        when(accountRepository.findByAccountNumber("ACC1"))
                .thenReturn(Optional.empty());

        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.transfer(request)
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenReceiverNotFound() {

        Account from = new Account();

        AccountTransferRequest request =
                new AccountTransferRequest();

        request.setFromAccount("ACC1");
        request.setToAccount("ACC2");
        request.setAmount(BigDecimal.valueOf(100));

        when(accountRepository.findByAccountNumber("ACC1"))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByAccountNumber("ACC2"))
                .thenReturn(Optional.empty());

        assertThrows(
                AccountNotFoundException.class,
                () -> accountService.transfer(request)
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenAmountIsZero() {

        Account from = new Account();
        from.setBalance(BigDecimal.valueOf(1000));

        Account to = new Account();
        to.setBalance(BigDecimal.valueOf(1000));

        AccountTransferRequest request =
                new AccountTransferRequest();

        request.setFromAccount("ACC1");
        request.setToAccount("ACC2");
        request.setAmount(BigDecimal.ZERO);

        when(accountRepository.findByAccountNumber("ACC1"))
                .thenReturn(Optional.of(from));

        when(accountRepository.findByAccountNumber("ACC2"))
                .thenReturn(Optional.of(to));

        assertThrows(
                IllegalArgumentException.class,
                () -> accountService.transfer(request)
        );
    }

}