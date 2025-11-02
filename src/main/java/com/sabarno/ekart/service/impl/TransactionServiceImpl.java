package com.sabarno.ekart.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.Transaction;
import com.sabarno.ekart.repository.SellerRepository;
import com.sabarno.ekart.repository.TransactionRepository;
import com.sabarno.ekart.service.TransactionService;

@Service
public class TransactionServiceImpl implements TransactionService{

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private SellerRepository sellerRepository;

    @Override
    public Transaction createTransaction(Order order) {
        Seller seller = sellerRepository.findById(order.getSellerId()).get();
        Transaction transaction = new Transaction();
        transaction.setSeller(seller);
        transaction.setCustomer(order.getUser());
        transaction.setOrder(order);
        return transactionRepository.save(transaction);
    }

    @Override
    public List<Transaction> getTransactionsBySellerId(UUID sellerId) throws Exception {
        return transactionRepository.findBySellerId(sellerId);
    }

    @Override
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

}
