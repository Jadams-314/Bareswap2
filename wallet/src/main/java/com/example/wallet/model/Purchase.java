package com.example.wallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Account account;

    @ManyToOne
    private Item item;

    private int quantity;
    private BigDecimal totalAmount;
    private LocalDateTime purchasedAt;

    protected Purchase() {}

    public Purchase(Account account, Item item, int quantity, BigDecimal totalAmount) {
        this.account = account;
        this.item = item;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.purchasedAt = LocalDateTime.now();
    }

    public Long getId() { 
        return id; 
    }
    public Account getAccount() { 
        return account; 
    }
    public Item getItem() { 
        return item; 
    }
    public int getQuantity() { 
        return quantity; 
    }
    public BigDecimal getTotalAmount() { 
        return totalAmount; 
    }
    public LocalDateTime getPurchasedAt() { 
        return purchasedAt; 
    }
}