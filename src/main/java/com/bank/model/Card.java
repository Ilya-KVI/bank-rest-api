package com.bank.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;


import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Card {

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    private String number;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Enumerated(EnumType.STRING)
    private CardStatus status;

    private BigDecimal balance = BigDecimal.ZERO;

    public Card() {

    }

    public void setNumber(String number) { this.number = number; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }
    public void setStatus(CardStatus status) { this.status = status; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }


    public Long getId() {
        return id;
    }
    public void setId(Long id) { this.id = id; }
    public LocalDate getExpirationDate() { return expirationDate; }
    public String getNumber() {
        return number;
    }
    public CardStatus getStatus() {
        return status;
    }
    public BigDecimal getBalance() {
        return balance;
    }
}