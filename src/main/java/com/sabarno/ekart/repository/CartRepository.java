package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, UUID>{
    Cart findByUserId(UUID userId);
}
