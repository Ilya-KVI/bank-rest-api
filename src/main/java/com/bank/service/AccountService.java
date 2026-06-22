package com.bank.service;

import com.bank.dto.AccountTransferRequest;
import com.bank.entity.Account;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.UserNotFoundException;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public List<Transaction> getAccountTransactions(
            String accountNumber
    ) {
        return transactionRepository.findByFromAccountOrToAccount(
                accountNumber,
                accountNumber
        );
    }

    @Transactional
    public void transfer(AccountTransferRequest request) {

        Account from = accountRepository
                .findByAccountNumber(request.getFromAccount())
                .orElseThrow(() ->
                        new AccountNotFoundException("Счет отправителя не найден"));

        Account to = accountRepository
                .findByAccountNumber(request.getToAccount())
                .orElseThrow(() ->
                        new AccountNotFoundException("Счет получателя не найден"));

        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Недостаточно средств");
        }

        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new IllegalArgumentException("Нельзя переводить на тот же счет");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <=0) {
            throw new IllegalArgumentException(
                    "Сумма должна быть больше нуля"
            );
        }

        from.setBalance(
                from.getBalance().subtract(request.getAmount())
        );

        to.setBalance(
                to.getBalance().add(request.getAmount())
        );

        accountRepository.save(from);
        accountRepository.save(to);

        Transaction transaction = Transaction.builder()
                .fromAccount(from.getAccountNumber())
                .toAccount(to.getAccountNumber())
                .amount(request.getAmount())
                .type("ACCOUNT_TRANSFER")
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);
    }


    public Account createAccount(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .user(user)
                .build();

        return accountRepository.save(account);
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }
}
