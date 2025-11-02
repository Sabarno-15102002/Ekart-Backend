package com.sabarno.ekart.service;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.User;

public interface CartService {

    public CartItem addCartItem(
        User user,
        Product product,
        String size,
        Integer quantity
    );

    public Cart findUserCart(User user);
}
