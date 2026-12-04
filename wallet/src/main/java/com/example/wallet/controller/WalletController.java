package com.example.wallet.controller;

import com.example.wallet.model.*;
import com.example.wallet.repository.*;
import com.example.wallet.service.PaymentService;
import com.example.wallet.service.PurchaseService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class WalletController {

    private final PurchaseService service;
    private final PaymentService payments;
    private final AccountRepository accounts;
    private final ItemRepository items;

    public WalletController(PurchaseService service, PaymentService payments,
                            AccountRepository accounts, ItemRepository items) {
        this.service = service;
        this.payments = payments;
        this.accounts = accounts;
        this.items = items;
    }

    record PurchaseRequest(Long accountId, Long itemId, int quantity) {}
    record CheckoutRequest(Long accountId, BigDecimal amount) {}
    record ConfirmRequest(String sessionId) {}

    @GetMapping("/items")
    public List<Item> listItems() {
        return items.findAll();
    }

    @GetMapping("/accounts/{id}")
    public Account getAccount(@PathVariable Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    @PostMapping("/purchases")
    public Purchase buy(@RequestBody PurchaseRequest r) {
        return service.buy(r.accountId(), r.itemId(), r.quantity());
    }

    @GetMapping("/accounts/{id}/purchases")
    public List<Purchase> history(@PathVariable Long id) {
        return service.history(id);
    }

    // DEMO ONLY: remove before going live
    @PostMapping("/deposits/demo")
    public Account demoDeposit(@RequestBody CheckoutRequest r) {
        return payments.demoDeposit(r.accountId(), r.amount());
    }

    // Real Stripe payments (used once you have a valid key)
    @PostMapping("/deposits/checkout")
    public Map<String, String> checkout(@RequestBody CheckoutRequest r) {
        return Map.of("url", payments.createCheckout(r.accountId(), r.amount()));
    }

    @PostMapping("/deposits/confirm")
    public Account confirm(@RequestBody ConfirmRequest r) {
        return payments.confirm(r.sessionId());
    }

    @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> handle(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}