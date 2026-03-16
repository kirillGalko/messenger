package com.example.messenger.repositories;

import com.example.messenger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUserName(String userName);

    boolean existsByUserName(String userName);

    @Query(value = "SELECT * FROM users WHERE user_name = :name OR first_name = :name OR last_name = :name",
            nativeQuery = true)
    List<User> findByUserNameOrFirstNameOrLastName(String name);

}
