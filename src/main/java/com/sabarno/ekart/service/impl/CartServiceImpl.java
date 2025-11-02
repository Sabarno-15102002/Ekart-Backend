package com.sabarno.ekart.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.CartItemRepository;
import com.sabarno.ekart.repository.CartRepository;
import com.sabarno.ekart.service.CartService;

@Service
public class CartServiceImpl implements CartService{

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Override
    public CartItem addCartItem(User user, Product product, String size, Integer quantity) {
        Cart cart = findUserCart(user);
        CartItem cartItem = cartItemRepository.findByCartAndProductAndSize(cart, product, size);
        if (cartItem == null) {
            cartItem = new CartItem();
            cartItem.setUserId(user.getId());
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setSize(size);
            cartItem.setQuantity(quantity);
            cartItem.setMRP(product.getMRP()*quantity);
            cartItem.setSellingPrice(product.getSellingPrice() * quantity);
            cart.getCartItems().add(cartItem);
            return cartItemRepository.save(cartItem);
        }
        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        return cartItemRepository.save(cartItem);
    }

    @Override
    public Cart findUserCart(User user) {
        Cart cart = cartRepository.findByUserId(user.getId());
        double totalPrice = 0;
        double discountedPrice = 0;
        int totalItems = 0;

        for(CartItem item : cart.getCartItems()){
            totalItems += item.getQuantity();
            totalPrice += item.getMRP();
            discountedPrice += item.getSellingPrice();
        }

        cart.setTotalItem(totalItems);
        cart.setTotalMRP(totalPrice);
        cart.setTotalSellingPrice(discountedPrice);
        cart.setDiscount(calculateDiscountPercentage(totalPrice, discountedPrice));
        return cart;
    }
    private int calculateDiscountPercentage(double mrp, double sellingPrice) {
        if (mrp <= 0) {
            throw new IllegalArgumentException("MRP must be greater than zero");
        }
        double discount = ((mrp - sellingPrice) / mrp) * 100;
        return (int) Math.round(discount);
    }


}
