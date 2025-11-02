package com.sabarno.ekart.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.sabarno.ekart.entity.Address;
import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.OrderItem;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.utility.OrderStatus;

public interface OrderService {

    Set<Order> createOrder(User user, Address shippingAddress, Cart cart);
    Order findOrderById(UUID id) throws Exception;
    List<Order> usersOrderHistory(UUID userId);
    List<Order> sellersOrder(UUID sellerId);
    Order updateOrderStatus(UUID orderId, OrderStatus status) throws Exception;
    Order cancelOrder(UUID orderId, User user) throws Exception;
    OrderItem findById(UUID id) throws Exception;
}
