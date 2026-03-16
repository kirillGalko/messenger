package com.example.messenger.repositories;

import com.example.messenger.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<Chat, Integer> {

    @Query(value = "SELECT * FROM chats WHERE owner = :user OR partner = :user",
            nativeQuery = true)
    List<Chat> getChatsByUser(@Param("user") String user);

    boolean existsByOwnerAndPartner(String firstUser, String secondUser);
}
