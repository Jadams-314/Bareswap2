package com.example.message.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Listing listing;       // which listing the chat is about

    @ManyToOne
    private AppUser sender;        // who sent it

    @ManyToOne
    private AppUser receiver;      // who it was sent to

    @Column(length = 1000)
    private String text;

    private LocalDateTime sentAt;  // when it was sent

    protected Message() {}

    public Message(Listing listing, AppUser sender, AppUser receiver, String text) {
        this.listing = listing;
        this.sender = sender;
        this.receiver = receiver;
        this.text = text;
        this.sentAt = LocalDateTime.now();
    }

    public Long getId() { 
        return id; 
    }
    public Listing getListing() { 
        return listing; 
    }
    public AppUser getSender() { 
        return sender; 
    }
    public AppUser getReceiver() { 
        return receiver; 
    }
    public String getText() { 
        return text; 
    }
    public LocalDateTime getSentAt() { 
        return sentAt; 
    }
}