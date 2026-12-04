package com.example.wallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity 
public class DepositRecords {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)          // the same payment can never be saved twice
    private String stripeSessionId;

    private Long accountId;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    protected DepositRecords() {}

    public DepositRecords(String stripeSessionId, Long accountId, BigDecimal amount) {
        this.stripeSessionId = stripeSessionId;
        this.accountId = accountId;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { 
        return id; 
    }
    public String getStripeSessionId() { 
        return stripeSessionId; 
    }
    public Long getAccountId() { 
        return accountId; 
    }
    public BigDecimal getAmount() { 
        return amount; 
    }
    public LocalDateTime getCreatedAt() { return createdAt; }

}
