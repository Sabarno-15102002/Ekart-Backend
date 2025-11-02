package com.sabarno.ekart.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Order;

public interface OrderRepository extends JpaRepository<Order,UUID>{

    List<Order> findByUserId(UUID userId);
    List<Order> findBySellerId(UUID sellerId);
}
