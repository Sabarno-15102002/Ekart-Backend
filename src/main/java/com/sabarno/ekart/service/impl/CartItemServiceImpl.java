package com.sabarno.ekart.service.impl;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.CartItemRepository;
import com.sabarno.ekart.service.CartItemService;

@Service
public class CartItemServiceImpl implements CartItemService{

    @Autowired
    private CartItemRepository cartItemRepository;

    @Override
    public CartItem updateCartItem(UUID userId, UUID id, CartItem cartItem) throws Exception{
        CartItem item = findCartItemById(id);
        User cartItemUser = item.getCart().getUser();

        if(cartItemUser.getId().equals(userId)){
            item.setQuantity(cartItem.getQuantity());
            item.setMRP(item.getQuantity() * item.getProduct().getMRP());
            item.setSellingPrice(item.getQuantity() * item.getProduct().getSellingPrice());
            return cartItemRepository.save(item);
        }
        throw new Exception("You can't update this cart item");
    }

    @Override
    public void deleteCartItem(UUID userId, UUID cartItemId) throws Exception{
        CartItem item = findCartItemById(cartItemId);
        User cartItemUser = item.getCart().getUser();

        if(cartItemUser.getId().equals(userId)){
            cartItemRepository.delete(item);
        }
        throw new Exception("You can't remove this cart item");

    }

    @Override
    public CartItem findCartItemById(UUID id) throws Exception{
        return cartItemRepository.findById(id).orElseThrow(() -> new Exception("Cart Item not found with id" + id));
    }

}
