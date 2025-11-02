package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.SellerReport;

public interface SellerReportRepository extends JpaRepository<SellerReport,UUID>{
    SellerReport findBySellerId(UUID sellerId);
}
