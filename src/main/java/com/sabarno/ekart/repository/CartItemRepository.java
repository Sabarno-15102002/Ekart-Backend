package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.Product;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    CartItem findByCartAndProductAndSize(
        Cart cart,
        Product product,
        String size
    );
}
