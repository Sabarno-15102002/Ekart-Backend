package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import com.sabarno.ekart.entity.Order;
import com.sabarno.ekart.entity.Transaction;

public interface TransactionService {

    Transaction createTransaction(Order order);
    List<Transaction> getTransactionsBySellerId(UUID sellerId) throws Exception;
    List<Transaction> getAllTransactions();
}
