package com.sabarno.ekart.controller;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.razorpay.PaymentLink;
import com.sabarno.ekart.entity.Address;
import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.OrderItem;
import com.sabarno.ekart.entity.PaymentOrder;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.SellerReport;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.PaymentOrderRepository;
import com.sabarno.ekart.response.PaymentLinkResponse;
import com.sabarno.ekart.service.CartService;
import com.sabarno.ekart.service.OrderService;
import com.sabarno.ekart.service.PaymentService;
import com.sabarno.ekart.service.SellerReportService;
import com.sabarno.ekart.service.SellerService;
import com.sabarno.ekart.service.UserService;
import com.sabarno.ekart.utility.PaymentMethod;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private CartService cartService;

    @Autowired
    private SellerService sellerService;

    @Autowired
    private SellerReportService sellerReportService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentOrderRepository paymentOrderRepository;

    @PostMapping()
    public ResponseEntity<PaymentLinkResponse> createOrderHandler(
        @RequestBody Address shippingAddress,
        @RequestParam PaymentMethod paymentMethod,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Cart cart = cartService.findUserCart(user);
        Set<Order> orders = orderService.createOrder(user, shippingAddress, cart);

        PaymentOrder paymentOrder = paymentService.createOrder(user, orders);

        PaymentLinkResponse response = new PaymentLinkResponse();

        if(paymentMethod.equals(PaymentMethod.RAZORPAY)){
            PaymentLink paymentLink = paymentService.createRazorpayPaymentLink(
                user,
                paymentOrder.getAmount(),
                paymentOrder.getId()
            );

            String paymentUrl = paymentLink.get("short_url");
            String paymentId = paymentLink.get("id");

            response.setPayment_link_url(paymentUrl);
            paymentOrder.setPaymentLinkId(paymentId);
            paymentOrderRepository.save(paymentOrder);
        }
        else{
            String paymentLink = paymentService.createStripePaymentLink(
                user,
                paymentOrder.getAmount(),
                paymentOrder.getId()
            );
            response.setPayment_link_url(paymentLink);
        }
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    @GetMapping("/user")
    public ResponseEntity<List<Order>> usersOrderHistoryHandler(
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        List<Order> orders = orderService.usersOrderHistory(user.getId());
        return new ResponseEntity<>(orders,HttpStatus.ACCEPTED);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
        @PathVariable UUID orderId
    ) throws Exception{
        Order order = orderService.findOrderById(orderId);
        return new ResponseEntity<>(order, HttpStatus.OK);
    }

    @GetMapping("/item/{orderId}")
    public ResponseEntity<OrderItem> getOrderItemById(
        @PathVariable UUID orderItemId
    ) throws Exception{
        OrderItem item = orderService.findById(orderItemId);
        return new ResponseEntity<>(item, HttpStatus.OK);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(
        @PathVariable UUID orderId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Order order = orderService.cancelOrder(orderId, user);
        
        Seller seller = sellerService.getSellerById(order.getSellerId());
        SellerReport sellerReport = sellerReportService.getSellerReport(seller);

        sellerReport.setCancelledOrders(sellerReport.getCancelledOrders() + 1);
        sellerReport.setTotalEarnings(sellerReport.getTotalRefunds() + order.getTotalSellingPrice());
        sellerReportService.updateSellerReport(sellerReport);

        return new ResponseEntity<>(order, HttpStatus.ACCEPTED);
    }
}
