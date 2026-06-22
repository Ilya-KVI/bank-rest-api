package com.bank.controller;

import com.bank.dto.TransferRequest;
import com.bank.service.CardService;
import com.bank.service.TransactionService;
import com.bank.model.Transaction;
import com.bank.model.Card;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final CardService cardService;

    @PostMapping
    public ResponseEntity<String> transfer(
            @Valid @RequestBody TransferRequest request
    ) {

        transactionService.transfer(request);

        return ResponseEntity.ok("Перевод выполнен успешно");
    }

    @GetMapping("/my/{cardId}")
    public List<Transaction> getMyTransactions(
            @PathVariable Long cardId
    ) {

        Card card = cardService.getCardEntity(cardId);

        return transactionService.getMyTransactions(
                card.getNumber()
        );
    }
}