package com.example.message.service;

import com.example.message.model.*;
import com.example.message.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class MessageService {

    // Safe shapes sent to the browser
    public record UserInfo(Long id, String name) {}
    public record ListingView(Long id, String title, BigDecimal price,
                              Long sellerId, String sellerName) {}
    public record MessageView(Long id, Long listingId, String listingTitle,
                              Long senderId, String senderName,
                              Long receiverId, String receiverName,
                              String text, LocalDateTime sentAt) {}
    public record ConversationView(Long listingId, String listingTitle,
                                   Long otherUserId, String otherUserName,
                                   String lastText, LocalDateTime lastSentAt) {}

    private final MessageRepository messages;
    private final ListingRepository listings;
    private final AppUserRepository users;

    public MessageService(MessageRepository messages, ListingRepository listings,
                          AppUserRepository users) {
        this.messages = messages;
        this.listings = listings;
        this.users = users;
    }

    public List<UserInfo> users() {
        return users.findAll().stream()
                .map(u -> new UserInfo(u.getId(), u.getName()))
                .toList();
    }

    public List<ListingView> listings() {
        return listings.findAll().stream()
                .map(l -> new ListingView(l.getId(), l.getTitle(), l.getPrice(),
                        l.getSeller().getId(), l.getSeller().getName()))
                .toList();
    }

    @Transactional
    public MessageView send(Long listingId, Long senderId, Long receiverId, String text) {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Message cannot be empty");
        if (text.length() > 1000)
            throw new IllegalArgumentException("Message is too long (max 1000 characters)");
        if (senderId == null || receiverId == null || senderId.equals(receiverId))
            throw new IllegalArgumentException("You can't message yourself");

        Listing listing = listings.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Listing not found"));
        AppUser sender = users.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        AppUser receiver = users.findById(receiverId)
                .orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        // Exactly one of the two people must be the listing's seller
        Long sellerId = listing.getSeller().getId();
        boolean senderIsSeller = sender.getId().equals(sellerId);
        boolean receiverIsSeller = receiver.getId().equals(sellerId);
        if (senderIsSeller == receiverIsSeller)
            throw new IllegalArgumentException(
                    "Messages must be between a buyer and the seller of this listing");

        return toView(messages.save(new Message(listing, sender, receiver, text.trim())));
    }

    public List<MessageView> thread(Long listingId, Long userId, Long otherId) {
        Listing listing = listings.findById(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Listing not found"));
        Long sellerId = listing.getSeller().getId();
        if (userId.equals(otherId) || !(userId.equals(sellerId) || otherId.equals(sellerId)))
            throw new IllegalArgumentException("Not a valid conversation for this listing");

        return messages.thread(listingId, userId, otherId).stream()
                .map(this::toView)
                .toList();
    }

    // Inbox: one line per conversation, newest first
    public List<ConversationView> inbox(Long userId) {
        Map<String, ConversationView> latest = new LinkedHashMap<>();
        for (Message m : messages.forUser(userId)) {
            AppUser other = m.getSender().getId().equals(userId) ? m.getReceiver() : m.getSender();
            String key = m.getListing().getId() + "-" + other.getId();
            latest.putIfAbsent(key, new ConversationView(
                    m.getListing().getId(), m.getListing().getTitle(),
                    other.getId(), other.getName(),
                    m.getText(), m.getSentAt()));
        }
        return new ArrayList<>(latest.values());
    }

    private MessageView toView(Message m) {
        return new MessageView(m.getId(),
                m.getListing().getId(), m.getListing().getTitle(),
                m.getSender().getId(), m.getSender().getName(),
                m.getReceiver().getId(), m.getReceiver().getName(),
                m.getText(), m.getSentAt());
    }
}