package com.bank.controller;

import com.bank.dto.CardResponseDto;
import com.bank.dto.CreateCardRequest;
import com.bank.model.Card;
import com.bank.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/cards")
@RequiredArgsConstructor
public class AdminCardController {

    private final CardService cardService;

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/activate")
    public String activateCard(@PathVariable Long id) {

        cardService.activateCard(id);

        return "Карта активирована";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/block-requests")
    public List<CardResponseDto> getBlockRequests() {
        return cardService.getPendingBlockRequests();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping ("/{id}")
    public String deleteCard(@PathVariable Long id) {

        cardService.deleteCard(id);

        return "Карта удалена";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/block")
    public String blockCard(@PathVariable Long id) {

        cardService.blockCard(id);

        return "Карта заблокирована";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<CardResponseDto> getAll() {
        return cardService.getAllCards();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Card create(@Valid @RequestBody CreateCardRequest request) {
        return cardService.createCard(request);
    }
}
