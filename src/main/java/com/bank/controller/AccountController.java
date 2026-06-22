package com.bank.controller;

import com.bank.entity.Account;
import com.bank.model.Transaction;
import com.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(
            @PathVariable String accountNumber
    ) {
        return ResponseEntity.ok(accountService.getAccountTransactions(accountNumber));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{userId}")
    public Account createAccount(@PathVariable Long userId) {
        return accountService.createAccount(userId);
    }
}
