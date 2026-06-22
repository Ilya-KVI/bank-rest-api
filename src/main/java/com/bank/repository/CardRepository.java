package com.bank.repository;

import com.bank.model.Card;
import com.bank.model.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository <Card, Long> {

    Optional<Card> findByIdAndUserId(Long cardId, Long userId);

    Optional<Card> findByIdAndUserUsername(
            Long id,
            String username
    );

    Page<Card> findByUserUsername(
            String username,
            Pageable pageable
    );

    List<Card> findByStatus(CardStatus status);

    List<Card> findByUserId(Long userId);

    Page<Card> findByUserId(Long userId, Pageable pageable);

    Page<Card> findByUserIdAndStatus(
            Long userId,
            CardStatus status,
            Pageable pageable
    );

    Page<Card> findByUserIdAndStatusAndNumberContaining(
            Long userId,
            CardStatus status,
            String number,
            Pageable pageable
    );

    Page<Card> findByUserIdAndNumberContaining(
            Long userId,
            String number,
            Pageable pageable
    );
}
