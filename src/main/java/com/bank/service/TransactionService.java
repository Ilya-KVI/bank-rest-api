package com.bank.service;

import com.bank.dto.TransferRequest;
import com.bank.exception.CardNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.model.Transaction;
import com.bank.model.Card;
import com.bank.model.CardStatus;
import com.bank.repository.CardRepository;
import com.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public List<Transaction> getMyTransactions(String cardNumber) {

        return transactionRepository.findByFromAccountOrToAccount(
                cardNumber,
                cardNumber
        );
    }

    @Transactional
    public void transfer(TransferRequest request) {

        Card fromCard = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new CardNotFoundException("Карта отправителя не найдена"));

        Card toCard = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new CardNotFoundException("Карта получателя не найдена"));

        BigDecimal amount = request.getAmount();

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Недостаточно средств");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма должна быть больше нуля");
        }

        if (fromCard.getUser() == null || toCard.getUser() == null) {
            throw new IllegalArgumentException("Владелец карты не найден");
        }

        if (!fromCard.getUser().getId().equals(toCard.getUser().getId())) {
            throw new IllegalArgumentException("Перевод возможен только между своими картами");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Карта отправителя не активна");
        }

        if (toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Карта получателя не активна");
        }



        fromCard.setBalance(fromCard.getBalance().subtract(amount));

        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transaction transaction = Transaction.builder()
                .fromAccount(fromCard.getNumber())
                .toAccount(toCard.getNumber())
                .amount(amount)
                .type("TRANSFER")
                .createdAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

    }
}