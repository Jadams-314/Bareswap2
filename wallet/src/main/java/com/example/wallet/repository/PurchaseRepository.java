package com.example.wallet.repository;

import com.example.wallet.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByAccountIdOrderByPurchasedAtDesc(Long accountId);
}