package com.sabarno.ekart.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Address;
import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.CartItem;
import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.OrderItem;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.AddressRepository;
import com.sabarno.ekart.repository.OrderItemRepository;
import com.sabarno.ekart.repository.OrderRepository;
import com.sabarno.ekart.service.OrderService;
import com.sabarno.ekart.utility.OrderStatus;
import com.sabarno.ekart.utility.PaymentStatus;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    public Set<Order> createOrder(User user, Address shippingAddress, Cart cart) {
        if (!user.getAddresses().contains(shippingAddress)) {
            user.getAddresses().add(shippingAddress);
        }

        Address address = addressRepository.save(shippingAddress);

        Map<UUID, List<CartItem>> itemsBySeller = cart.getCartItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getSeller().getId()));
        
        Set<Order> orders = new HashSet<>();

        for(Map.Entry<UUID, List<CartItem>> entry: itemsBySeller.entrySet()){
            UUID sellerId = entry.getKey();
            List<CartItem> items = entry.getValue();

            double totalOrderPrice = items.stream().mapToDouble(
                CartItem::getSellingPrice
            ).sum();

            double totalMrpPrice = items.stream().mapToDouble(
                CartItem::getMRP
            ).sum();

            int totalItems = items.stream().mapToInt(CartItem::getQuantity).sum();

            Order newOrder = new Order();
            newOrder.setUser(user);
            newOrder.setSellerId(sellerId);
            newOrder.setShippingAddress(address);
            newOrder.setTotalMRP(totalMrpPrice);
            newOrder.setTotalSellingPrice(totalOrderPrice);
            newOrder.setTotalItems(totalItems);
            newOrder.setOrderStatus(OrderStatus.PENDING);
            newOrder.getPaymentDetails().setStatus(PaymentStatus.PENDING);

            Order savedOrder = orderRepository.save(newOrder);
            orders.add(savedOrder);

            List<OrderItem> orderItems = new ArrayList<>();
            for(CartItem item : items){
                OrderItem orderItem = new OrderItem();
                orderItem.setUserId(item.getUserId());
                orderItem.setMRP(item.getMRP());
                orderItem.setOrder(savedOrder);
                orderItem.setSellingPrice(item.getSellingPrice());
                orderItem.setProduct(item.getProduct());
                orderItem.setSize(item.getSize());
                orderItem.setQuantity(item.getQuantity());
                savedOrder.getOrderItems().add(orderItem);

                OrderItem savedOrderItem = orderItemRepository.save(orderItem);
                orderItems.add(savedOrderItem);
            }
        }
        return orders;
    }

    @Override
    public Order findOrderById(UUID id) throws Exception {
        return orderRepository.findById(id).orElseThrow(() -> new Exception("Order Not Found with id "+ id));
    }

    @Override
    public List<Order> usersOrderHistory(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public List<Order> sellersOrder(UUID sellerId) {
        return orderRepository.findBySellerId(sellerId);
    }

    @Override
    public Order updateOrderStatus(UUID orderId, OrderStatus status) throws Exception {
        Order order = findOrderById(orderId);
        order.setOrderStatus(status);
        return orderRepository.save(order);
    }

    @Override
    public Order cancelOrder(UUID orderId, User user) throws Exception {
        Order order = findOrderById(orderId);
        if(!user.getId().equals(order.getUser().getId())){
            throw new Exception("Not Authorized to access this order");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Override
    public OrderItem findById(UUID id) throws Exception {
        return orderItemRepository.findById(id).orElseThrow(() -> new Exception("Order Item doesn't exist.."));
    }

}
