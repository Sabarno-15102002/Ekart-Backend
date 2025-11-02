package com.sabarno.ekart.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.PaymentOrder;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.SellerReport;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.response.ApiResponse;
import com.sabarno.ekart.service.OrderService;
import com.sabarno.ekart.service.PaymentService;
import com.sabarno.ekart.service.SellerReportService;
import com.sabarno.ekart.service.SellerService;
import com.sabarno.ekart.service.TransactionService;
import com.sabarno.ekart.service.UserService;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private UserService userService;

    @Autowired
    private SellerService sellerService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private SellerReportService sellerReportService;

    @GetMapping("/api/payment/{paymentId}")
    public ResponseEntity<ApiResponse> paymentSuccessHandler(
        @PathVariable UUID paymentId,
        @RequestParam String paymentLinkId,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{

        User user = userService.getUserByJwtToken(jwt);

        PaymentOrder paymentOrder = paymentService.getPaymentOrderByPaymentId(paymentLinkId);

        boolean paymentSuccess = paymentService.ProceedPaymentOrder(paymentOrder, paymentId, paymentLinkId);

        if(paymentSuccess){

            for(Order order: paymentOrder.getOrders()){
                transactionService.createTransaction(order);
                Seller seller = sellerService.getSellerById(order.getSellerId());
                SellerReport sellerReport = sellerReportService.getSellerReport(seller);
                sellerReport.setTotalOrders(sellerReport.getTotalOrders() + 1);
                sellerReport.setTotalEarnings(sellerReport.getTotalEarnings() + order.getTotalSellingPrice());
                sellerReport.setTotalSells(sellerReport.getTotalSells() + order.getOrderItems().size());
                sellerReportService.updateSellerReport(sellerReport);
            }

        }
        ApiResponse response = new ApiResponse();
        response.setMessage("Payment Successful and Orders Placed");

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
