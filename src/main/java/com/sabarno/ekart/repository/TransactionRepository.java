package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Transaction;
import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, UUID>{

    List<Transaction> findBySellerId(UUID sellerId);
}
