package com.example.wallet;

import com.example.wallet.model.Account;
import com.example.wallet.model.Item;
import com.example.wallet.repository.AccountRepository;
import com.example.wallet.repository.ItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class WalletApplication {

    public static void main(String[] args) {
        SpringApplication.run(WalletApplication.class, args);
    }

    //Test data for development only. Remove before going live.
   @Bean
CommandLineRunner seed(AccountRepository a, ItemRepository i) {
    return args -> {
        if (a.count() == 0) {
            a.save(new Account("Joe", new BigDecimal("1000.00")));
        }
        if (i.count() == 0) {
            i.save(new Item("Headphones", new BigDecimal("30.00"), 5));
            i.save(new Item("Laptop", new BigDecimal("500.00"), 10));
            i.save(new Item("USB Cable", new BigDecimal("8.00"), 3));
        }
    };
}

    // Development only: opens the store in your browser. Delete before going live.
    @Bean
    CommandLineRunner openBrowser() {
        return args -> {
            try {
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("mac")) {
                    new ProcessBuilder("open", "http://localhost:8080").start();
                } else if (os.contains("win")) {
                    new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler",
                            "http://localhost:8080").start();
                } else {
                    new ProcessBuilder("xdg-open", "http://localhost:8080").start();
                }
            } catch (Exception e) {
                System.out.println("Open http://localhost:8080 in your browser.");
            }
        };
    }
}