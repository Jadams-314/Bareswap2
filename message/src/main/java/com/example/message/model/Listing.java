package com.example.message.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity 
public class Listing {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private BigDecimal price;

    @ManyToOne 
    private AppUser seller;
    protected Listing() {}
    public Listing(String title, BigDecimal price, AppUser seller) {
        this.title = title;
        this.price =price;
        this.seller = seller;
    }

    public Long getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public BigDecimal getPrice() {
        return price;
    }
    public AppUser getSeller() {
        return seller;
    }
    
}
