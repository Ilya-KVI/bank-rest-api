package com.bank.controller;


import com.bank.dto.CardResponseDto;
import com.bank.dto.CreateCardRequest;
import com.bank.dto.TransferRequest;
import com.bank.model.Card;
import com.bank.model.CardStatus;
import com.bank.service.CardService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;


import java.util.List;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final CardService cardService;


    public CardController(CardService cardService) {
        this.cardService = cardService;
    }



    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public Page<CardResponseDto> getUserCards (
            Authentication authentication,
            @RequestParam int page,
            @RequestParam int size
    ) {
        String username = authentication.getName();

        return cardService.getUserCardsByUsername(username, PageRequest.of(page, size));
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my/{id}")
    public CardResponseDto getMyCard(@PathVariable Long id) {

        return cardService.getMyCard(id);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my")
    public Page<CardResponseDto> getMyCards(
            @RequestParam(required = false) CardStatus status,

            @RequestParam(required = false) String search,

            Pageable pageable,

            Authentication authentication
    ) {

        return cardService.getMyCards(
                authentication.getName(),
                status,
                search,
                pageable
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{id}/request-block")
    public String requestBlock(@PathVariable Long id, Authentication authentication) {

        cardService.requestBlock(id, authentication.getName());

        return "Запрос на блокировку отправлен";
    }
}







