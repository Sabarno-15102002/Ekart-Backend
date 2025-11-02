package com.sabarno.ekart.service;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.entity.Wishlist;

public interface WishlistService {

    Wishlist createWishlist(User user);
    Wishlist getWishlistByUserId(User user);
    Wishlist addProductToWishlist(User user, Product product);
}
