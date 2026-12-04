package com.example.wallet.service;

import com.example.wallet.model.*;
import com.example.wallet.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PurchaseService {
    private final AccountRepository accounts;
    private final ItemRepository items;
    private final PurchaseRepository purchases;

    public PurchaseService(AccountRepository accounts, ItemRepository items,
                           PurchaseRepository purchases) {
        this.accounts = accounts;
        this.items = items;
        this.purchases = purchases;
    }

    @Transactional
    public Purchase buy(Long accountId, Long itemId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        Account account = accounts.findByIdForUpdate(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        Item item = items.findByIdForUpdate(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found"));

        // 1. Verify before completing the purchase
        if (!item.isAvailable(quantity))
            throw new IllegalStateException("Only " + item.getQuantity() + " left in stock");

        BigDecimal total = item.getPrice().multiply(BigDecimal.valueOf(quantity));
        if (!account.hasFunds(total))
            throw new IllegalStateException("Insufficient funds");

        // 2. Deduct the money and update the stock
        account.deduct(total);
        item.reduceStock(quantity);

        // 3. Record the purchase
        return purchases.save(new Purchase(account, item, quantity, total));
    }

    public List<Purchase> history(Long accountId) {
        return purchases.findByAccountIdOrderByPurchasedAtDesc(accountId);
    }
}