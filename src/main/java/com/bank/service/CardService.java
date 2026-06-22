package com.bank.service;

import com.bank.dto.CardResponseDto;
import com.bank.dto.CreateCardRequest;
import com.bank.exception.CardAccessDeniedException;
import com.bank.exception.CardNotFoundException;
import com.bank.exception.UserNotFoundException;
import com.bank.model.Card;
import com.bank.model.CardStatus;
import com.bank.model.User;
import com.bank.repository.CardRepository;
import com.bank.repository.UserRepository;
import com.bank.util.CardMaskUtil;
import com.bank.util.EncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;


    public void requestBlock(Long id, String username) {
        Card card = cardRepository.findById(id).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        if (!card.getUser().getUsername().equals(username)) {
            throw new CardAccessDeniedException("Это не ваша карта");
        }

        card.setStatus(CardStatus.PENDING_BLOCK);

        cardRepository.save(card);
    }

    public Card createCard(CreateCardRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() ->
                        new UserNotFoundException("Пользователь не найден"));

        Card card = new Card();

        card.setNumber(EncryptionUtil.encrypt(request.getNumber()));
        card.setExpirationDate(request.getExpirationDate());
        card.setBalance(request.getBalance());
        card.setUser(user);
        card.setStatus(CardStatus.ACTIVE);

        return cardRepository.save(card);
    }

    public Page<CardResponseDto> getMyCards(
            String username,
            CardStatus status,
            String search,
            Pageable pageable
    ) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UserNotFoundException("Пользователь не найден"));

        Page<Card> cards;

        if (search != null && !search.isBlank()) {

            if (status != null) {

                cards = cardRepository.findByUserIdAndStatusAndNumberContaining(
                        user.getId(),
                        status,
                        search,
                        pageable
                );

            } else {

                cards = cardRepository.findByUserIdAndNumberContaining(
                        user.getId(),
                        search,
                        pageable
                );
            }

        } else {

            if (status != null) {

                cards = cardRepository.findByUserIdAndStatus(
                        user.getId(),
                        status,
                        pageable
                );

            } else {

                cards = cardRepository.findByUserId(
                        user.getId(),
                        pageable
                );
            }
        }

        return cards.map(this::toDto);
    }

    public List<CardResponseDto> getPendingBlockRequests() {

        return cardRepository.findByStatus(CardStatus.PENDING_BLOCK)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public CardResponseDto getMyCard(Long cardId) {

        String username = getCurrentUsername();

        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("Пользователь не найден"));

        Card card = cardRepository.findByIdAndUserId(
                cardId,
                user.getId()
        ).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        return toDto(card);
    }

    private String getCurrentUsername() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return authentication.getName();
    }

    public Page<CardResponseDto> getUserCardsByUsername(
            String username,
            Pageable pageable
    ) {
        return cardRepository.findByUserUsername(
                username,
                pageable
        ).map(this::toDto);
    }

    public List<CardResponseDto> getAllCards() {
        return cardRepository.findAll()
                .stream()
                .map(card -> CardResponseDto.builder()
                        .id(card.getId())
                        .cardNumber(CardMaskUtil.maskCardNumber(EncryptionUtil.decrypt(card.getNumber())))
                        .balance(card.getBalance())
                        .status(card.getStatus())
                        .build())
                .toList();
    }

    public Page<Card> getUserCards(Long userId, Pageable pageable) {
        return cardRepository.findByUserId(userId, pageable);
    }

    public void blockCard(Long id) {
        Card card = cardRepository.findById(id).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }

    public Card save(Card card) {
        return cardRepository.save(card);
    }

    public void activateCard(Long id) {

        Card card = cardRepository.findById(id).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));
        card.setStatus(CardStatus.ACTIVE);

        cardRepository.save(card);
    }

    private CardResponseDto toDto(Card card) {

        String decrypted = EncryptionUtil.decrypt(card.getNumber());

        String masked = CardMaskUtil.maskCardNumber(decrypted);

        return CardResponseDto.builder()
                .id(card.getId())
                .cardNumber(masked)
                .owner(card.getUser().getUsername())
                .expirationDate(card.getExpirationDate())
                .balance(card.getBalance())
                .status(card.getStatus())
                .build();
    }

    public CardResponseDto findMyCardById(
            Long cardId,
            String username
    ) {
        Card card = cardRepository.findByIdAndUserUsername(
                cardId,
                username
        ).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        return toDto(card);
    }

    public Card getCardEntity(Long cardId) {

        String username = getCurrentUsername();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UserNotFoundException("Пользователь не найден"));

        return cardRepository.findByIdAndUserId(
                cardId,
                user.getId()
        ).orElseThrow(() ->
                new CardNotFoundException("Карта не найдена"));
    }

    public void deleteCard(Long id) {

        Card card = cardRepository.findById(id).orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        cardRepository.delete(card);
    }
}