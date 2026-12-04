package com.example.wallet.repository;

import com.example.wallet.model.DepositRecords;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepositRecordRepository extends JpaRepository<DepositRecords, Long> {
    boolean existsByStripeSessionId(String stripeSessionId);
}