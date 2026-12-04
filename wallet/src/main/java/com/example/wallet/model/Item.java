package com.example.wallet.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private BigDecimal price;
    private int quantity;

    protected Item() {}

    public Item(String name, BigDecimal price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public boolean isAvailable(int requested) {
        return quantity >= requested;
    }

    public void reduceStock(int requested) {
        if (!isAvailable(requested)) throw new IllegalStateException("Not enough stock");
        quantity -= requested;
    }

    public Long getId() { 
        return id; 
    }
    public String getName() { 
        return name; 
    }
    public BigDecimal getPrice() {
         return price; 
        }
    public int getQuantity() { 
        return quantity; 
    }
}