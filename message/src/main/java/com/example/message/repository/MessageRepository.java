package com.example.message.repository;

import com.example.message.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    // One conversation: same listing, between person A and person B, oldest first
    @Query("select m from Message m where m.listing.id = :listingId " +
           "and ((m.sender.id = :a and m.receiver.id = :b) " +
           "  or (m.sender.id = :b and m.receiver.id = :a)) " +
           "order by m.sentAt asc, m.id asc")
    List<Message> thread(@Param("listingId") Long listingId,
                         @Param("a") Long a,
                         @Param("b") Long b);

    // Everything a user sent or received, newest first (builds the inbox)
    @Query("select m from Message m where m.sender.id = :userId or m.receiver.id = :userId " +
           "order by m.sentAt desc, m.id desc")
    List<Message> forUser(@Param("userId") Long userId);
}