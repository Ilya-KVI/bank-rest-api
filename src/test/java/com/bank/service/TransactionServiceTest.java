package com.bank.service;

import com.bank.dto.TransferRequest;
import com.bank.exception.CardNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.model.Card;
import com.bank.model.CardStatus;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.repository.CardRepository;
import com.bank.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void transfer_ShouldMoveMoneyBetweenCards() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(1000));
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setUser(user);
        fromCard.setNumber("1111");

        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(500));
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setUser(user);
        toCard.setNumber("2222");

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(300));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        transactionService.transfer(request);

        assertEquals(
                BigDecimal.valueOf(700),
                fromCard.getBalance()
        );

        assertEquals(
                BigDecimal.valueOf(800),
                toCard.getBalance()
        );

        verify(cardRepository, times(2))
                .save(any(Card.class));

        verify(transactionRepository)
                .save(any(Transaction.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenBalanceIsNotEnough() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(100));
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(500));
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setUser(user);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(300));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Недостаточно средств",
                exception.getMessage()
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenAmountIsNegative() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setUser(user);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000));

        Card toCard = new Card();
        toCard.setUser(user);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(1000));

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(-100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> transactionService.transfer(request)
                );

        assertEquals(
                "Сумма должна быть больше нуля",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenCardsBelongToDifferentUsers() {

        User firstUser = new User();
        firstUser.setId(1L);

        User secondUser = new User();
        secondUser.setId(2L);

        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(1000));
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setUser(firstUser);

        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(500));
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setUser(secondUser);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Перевод возможен только между своими картами",
                exception.getMessage()
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenSenderCardIsBlocked() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(1000));
        fromCard.setStatus(CardStatus.BLOCKED);
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(500));
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setUser(user);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Карта отправителя не активна",
                exception.getMessage()
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void transfer_ShouldThrowException_WhenAmountIsZero() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setUser(user);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000));

        Card toCard = new Card();
        toCard.setUser(user);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(1000));

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.ZERO);

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Сумма должна быть больше нуля",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenSenderCardNotFound() {

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Карта отправителя не найдена",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenRecipientCardNotFound() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setUser(user);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Карта получателя не найдена",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenRecipientCardIsBlocked() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setBalance(BigDecimal.valueOf(1000));
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setUser(user);

        Card toCard = new Card();
        toCard.setBalance(BigDecimal.valueOf(1000));
        toCard.setStatus(CardStatus.BLOCKED);
        toCard.setUser(user);

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Карта получателя не активна",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldThrowException_WhenCardOwnerNotFound() {

        Card fromCard = new Card();
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000));

        Card toCard = new Card();
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(1000));

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                "Владелец карты не найден",
                exception.getMessage()
        );
    }

    @Test
    void transfer_ShouldNotChangeBalances_WhenExceptionOccurs() {

        User user = new User();
        user.setId(1L);

        Card fromCard = new Card();
        fromCard.setUser(user);
        fromCard.setStatus(CardStatus.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(100));

        Card toCard = new Card();
        toCard.setUser(user);
        toCard.setStatus(CardStatus.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(500));

        TransferRequest request = new TransferRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(1000));

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(fromCard));

        when(cardRepository.findById(2L))
                .thenReturn(Optional.of(toCard));

        assertThrows(
                RuntimeException.class,
                () -> transactionService.transfer(request)
        );

        assertEquals(
                BigDecimal.valueOf(100),
                fromCard.getBalance()
        );

        assertEquals(
                BigDecimal.valueOf(500),
                toCard.getBalance()
        );
    }
}