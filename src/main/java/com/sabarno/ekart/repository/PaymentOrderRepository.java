package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.PaymentOrder;


public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, UUID>{

    PaymentOrder findByPaymentLinkId(String paymentLinkId);
}
