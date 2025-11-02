package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.Coupon;


public interface CouponRepository extends JpaRepository<Coupon, UUID>{
    Coupon findByCode(String code);
}
