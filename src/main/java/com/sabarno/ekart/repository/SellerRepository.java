package com.sabarno.ekart.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.utility.AccountStatus;

public interface SellerRepository extends JpaRepository<Seller, UUID> {
    Seller findByEmail(String email);
    List<Seller> findByAccountStatus(AccountStatus status);
}
