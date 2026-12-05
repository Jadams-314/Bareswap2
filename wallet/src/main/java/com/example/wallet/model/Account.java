package com.example.wallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ownerName;
    private BigDecimal balance;

    protected Account() {}

    public Account(String ownerName, BigDecimal balance) {
        this.ownerName = ownerName;
        this.balance = balance;
    }

    public boolean hasFunds(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }

    public void deduct(BigDecimal amount) {
        if (!hasFunds(amount)) throw new IllegalStateException("Insufficient funds");
        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0)
            throw new IllegalArgumentException("Deposit must be positive");
        balance = balance.add(amount);
    }

    public Long getId() { 
        return id; 
    }
    public String getOwnerName() { 
        return ownerName; 
    }
    public BigDecimal getBalance() { 
        return balance; 
    }
}