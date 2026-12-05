package com.example.message.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    protected AppUser() {}

    public AppUser(String name) {
        this.name = name;
    }

    public Long getId() { 
        return id; 
    }
    public String getName() { 
        return name; 
    }
}