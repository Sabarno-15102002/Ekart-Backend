package com.sabarno.ekart.service;

import java.util.Set;
import java.util.UUID;

import com.razorpay.PaymentLink;
import com.razorpay.RazorpayException;
import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.PaymentOrder;
import com.sabarno.ekart.entity.User;

public interface PaymentService {

    PaymentOrder createOrder(User user, Set<Order> orders);
    PaymentOrder getPaymentOrderById(UUID orderId) throws Exception;
    PaymentOrder getPaymentOrderByPaymentId(String paymentLinkId) throws Exception;
    Boolean ProceedPaymentOrder(
        PaymentOrder paymentOrder,
        UUID paymentId,
        String paymentLinkId
    ) throws RazorpayException;
    PaymentLink createRazorpayPaymentLink(
        User user,
        Double amount,
        UUID orderId
    ) throws Exception;
    String createStripePaymentLink(
        User user,
        Double amount,
        UUID orderId
    ) throws Exception;
}
