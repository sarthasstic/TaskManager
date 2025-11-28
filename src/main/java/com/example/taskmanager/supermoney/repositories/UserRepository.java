package com.example.taskmanager.supermoney.repositories;



import com.example.taskmanager.supermoney.models.User;

import java.util.Optional;
import java.util.Set;

public interface UserRepository {
    User saveIfAbsent(String name);
    Optional<User> findByName(String name);
    Set<User> findAllUsers();
}

