package com.neo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.neo.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameAndEmail(String username, String email);
}

