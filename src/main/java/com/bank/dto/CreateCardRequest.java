package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateCardRequest {

    @NotBlank(message = "Номер карты обязателен")
    private String number;

    @NotNull(message = "Дата окончания обязательна")
    private LocalDate expirationDate;

    @NotNull(message = "Баланс обязателен")
    @DecimalMin(value = "0.0", message = "Баланс не может быть отрицательным")
    private BigDecimal balance;

    @NotNull(message = "ID пользователя обязателен")
    private Long userId;
}