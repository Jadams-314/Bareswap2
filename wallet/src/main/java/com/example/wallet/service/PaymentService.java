package com.example.wallet.service;

import com.example.wallet.model.*;
import com.example.wallet.repository.*;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
public class PaymentService {
    private static final BigDecimal MIN = new BigDecimal("5.00");
    private static final BigDecimal MAX = new BigDecimal("1000.00");

    private final AccountRepository accounts;
    private final DepositRecordRepository deposits;
    private final boolean demoEnabled;

    public PaymentService(AccountRepository accounts, DepositRecordRepository deposits,
                          @Value("${stripe.secret-key}") String secretKey,
                          @Value("${payments.demo-enabled:false}") boolean demoEnabled) {
        this.accounts = accounts;
        this.deposits = deposits;
        this.demoEnabled = demoEnabled;
        Stripe.apiKey = secretKey.trim();
    }

    // DEMO ONLY: adds money without any real payment. Remove before going live.
    @Transactional
    public Account demoDeposit(Long accountId, BigDecimal amount) {
        if (!demoEnabled) throw new IllegalStateException("Demo deposits are disabled");
        if (amount == null || amount.compareTo(MIN) < 0 || amount.compareTo(MAX) > 0)
            throw new IllegalArgumentException("Deposit must be between $5 and $1000");

        Account account = accounts.findByIdForUpdate(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        account.deposit(amount);
        deposits.save(new DepositRecords("demo-" + UUID.randomUUID(), accountId, amount));
        return account;
    }

    // REAL PAYMENTS (needs a valid Stripe key): create the Stripe card page
    public String createCheckout(Long accountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(MIN) < 0 || amount.compareTo(MAX) > 0)
            throw new IllegalArgumentException("Deposit must be between $5 and $1000");
        if (accounts.findById(accountId).isEmpty())
            throw new IllegalArgumentException("Account not found");

        long cents = amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValue();

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:8080/?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl("http://localhost:8080/")
                .putMetadata("accountId", accountId.toString())
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount(cents)
                                .setProductData(
                                        SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                .setName("BareSwap Vault deposit")
                                                .build())
                                .build())
                        .build())
                .build();
        try {
            return Session.create(params).getUrl();
        } catch (StripeException e) {
            throw new IllegalStateException("Could not start payment: " + e.getMessage());
        }
    }

    // REAL PAYMENTS: verify the payment with Stripe, then add the money once
    @Transactional
    public Account confirm(String sessionId) {
        Session session;
        try {
            session = Session.retrieve(sessionId);
        } catch (StripeException e) {
            throw new IllegalStateException("Could not verify payment");
        }

        if (!"paid".equals(session.getPaymentStatus()))
            throw new IllegalStateException("Payment was not completed");
        if (deposits.existsByStripeSessionId(sessionId))
            throw new IllegalStateException("This payment was already added");

        Long accountId = Long.valueOf(session.getMetadata().get("accountId"));
        BigDecimal amount = BigDecimal.valueOf(session.getAmountTotal()).movePointLeft(2);

        Account account = accounts.findByIdForUpdate(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        account.deposit(amount);
        deposits.save(new DepositRecords(sessionId, accountId, amount));
        return account;
    }
}