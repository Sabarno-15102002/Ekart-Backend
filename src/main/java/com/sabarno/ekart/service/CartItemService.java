package com.sabarno.ekart.service;

import java.util.UUID;

import com.sabarno.ekart.entity.CartItem;

public interface CartItemService {

    CartItem updateCartItem(UUID userId, UUID id, CartItem cartItem) throws Exception;
    void deleteCartItem(UUID userId, UUID cartItemId) throws Exception;
    CartItem findCartItemById(UUID id) throws Exception;
}
