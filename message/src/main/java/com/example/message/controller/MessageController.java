package com.example.message.controller;

import com.example.message.service.MessageService;
import com.example.message.service.MessageService.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    record SendRequest(Long listingId, Long senderId, Long receiverId, String text) {}

    @GetMapping("/users")
    public List<UserInfo> users() {
        return service.users();
    }

    @GetMapping("/listings")
    public List<ListingView> listings() {
        return service.listings();
    }

    @PostMapping("/messages")
    public MessageView send(@RequestBody SendRequest r) {
        return service.send(r.listingId(), r.senderId(), r.receiverId(), r.text());
    }

    @GetMapping("/messages")
    public List<MessageView> thread(@RequestParam Long listingId,
                                    @RequestParam Long userId,
                                    @RequestParam Long otherId) {
        return service.thread(listingId, userId, otherId);
    }

    @GetMapping("/users/{id}/conversations")
    public List<ConversationView> inbox(@PathVariable Long id) {
        return service.inbox(id);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handle(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}