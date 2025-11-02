package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.User;


public interface UserRepository extends JpaRepository<User,UUID>{

    User findByEmail(String email);
}
