package com.example.message;

import com.example.message.model.AppUser;
import com.example.message.model.Listing;
import com.example.message.repository.AppUserRepository;
import com.example.message.repository.ListingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class MessageApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageApplication.class, args);
    }

    // Test data: two people and two listings (added only when the tables are empty)
    @Bean
    CommandLineRunner seed(AppUserRepository users, ListingRepository listings) {
        return args -> {
            if (users.count() == 0) {
                AppUser joe = users.save(new AppUser("Joe"));
                AppUser ana = users.save(new AppUser("Ana"));
                listings.save(new Listing("Vintage Camera", new BigDecimal("120.00"), ana));
                listings.save(new Listing("Mountain Bike", new BigDecimal("200.00"), joe));
            }
        };
    }
}