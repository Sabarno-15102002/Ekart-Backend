package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Wishlist;

public interface WishlistRepository extends JpaRepository<Wishlist, UUID>{

    Wishlist findByUserId(UUID userId);
}
