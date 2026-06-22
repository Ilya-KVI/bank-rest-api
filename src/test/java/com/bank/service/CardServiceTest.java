package com.bank.service;

import com.bank.dto.CreateCardRequest;
import com.bank.exception.CardAccessDeniedException;
import com.bank.exception.CardNotFoundException;
import com.bank.model.Card;
import com.bank.model.User;
import com.bank.repository.CardRepository;
import com.bank.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.bank.model.CardStatus;
import com.bank.exception.UserNotFoundException;
import com.bank.model.CardStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardService cardService;

    @Test
    void createCard_ShouldCreateCardSuccessfully() {

        User user = new User();
        user.setId(1L);

        CreateCardRequest request = new CreateCardRequest();
        request.setUserId(1L);
        request.setNumber("1234567812345678");
        request.setBalance(BigDecimal.valueOf(1000));
        request.setExpirationDate(
                LocalDate.of(2030, 1, 1)
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(cardRepository.save(any(Card.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        Card result = cardService.createCard(request);

        assertNotNull(result);

        assertEquals(
                CardStatus.ACTIVE,
                result.getStatus()
        );

        assertEquals(
                BigDecimal.valueOf(1000),
                result.getBalance()
        );

        verify(userRepository)
                .findById(1L);

        verify(cardRepository)
                .save(any(Card.class));
    }

    @Test
    void createCard_ShouldThrowException_WhenUserNotFound() {

        CreateCardRequest request = new CreateCardRequest();
        request.setUserId(999L);

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                UserNotFoundException.class,
                () -> cardService.createCard(request)
        );

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void requestBlock_ShouldChangeStatusToPendingBlock() {

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);
        card.setUser(user);

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(card));

        cardService.requestBlock(1L, "testuser");

        assertEquals(
                CardStatus.PENDING_BLOCK,
                card.getStatus()
        );

        verify(cardRepository)
                .save(card);
    }

    @Test
    void requestBlock_ShouldThrowException_WhenCardNotFound() {

        when(cardRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> cardService.requestBlock(
                        1L,
                        "testuser"
                )
        );

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void requestBlock_ShouldThrowException_WhenCardBelongsToAnotherUser() {

        User owner = new User();
        owner.setUsername("owner");

        Card card = new Card();
        card.setUser(owner);

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(card));

        assertThrows(
                CardAccessDeniedException.class,
                () -> cardService.requestBlock(
                        1L,
                        "anotherUser"
                )
        );

        verify(cardRepository, never())
                .save(any(Card.class));
    }

    @Test
    void blockCard_ShouldChangeStatusToBlocked() {

        Card card = new Card();
        card.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(card));

        cardService.blockCard(1L);

        assertEquals(
                CardStatus.BLOCKED,
                card.getStatus()
        );

        verify(cardRepository).save(card);
    }

    @Test
    void activateCard_ShouldChangeStatusToActive() {

        Card card = new Card();
        card.setStatus(CardStatus.BLOCKED);

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(card));

        cardService.activateCard(1L);

        assertEquals(
                CardStatus.ACTIVE,
                card.getStatus()
        );

        verify(cardRepository).save(card);
    }

    @Test
    void deleteCard_ShouldDeleteExistingCard() {

        Card card = new Card();

        when(cardRepository.findById(1L))
                .thenReturn(Optional.of(card));

        cardService.deleteCard(1L);

        verify(cardRepository).delete(card);
    }

    @Test
    void activateCard_ShouldThrowException_WhenCardNotFound() {

        when(cardRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> cardService.activateCard(1L)
        );
    }

    @Test
    void deleteCard_ShouldThrowException_WhenCardNotFound() {

        when(cardRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> cardService.deleteCard(1L)
        );
    }

    @Test
    void blockCard_ShouldThrowException_WhenCardNotFound() {

        when(cardRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> cardService.blockCard(1L)
        );
    }
}