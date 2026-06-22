package com.bank.dto;

import com.bank.model.CardStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardResponseDto {

    private Long id;

    private String cardNumber;

    private String owner;

    private LocalDate expirationDate;

    private BigDecimal balance;

    private CardStatus status;
}
