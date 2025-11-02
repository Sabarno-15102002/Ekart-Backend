package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Coupon;
import com.sabarno.ekart.entity.User;

public interface CouponService {

    Cart applyCoupon(String code, Double orderValue, User user) throws Exception;
    Cart removeCoupon(String code, User user) throws Exception;
    Coupon findCouponById(UUID id) throws Exception;
    Coupon createCoupon(Coupon coupon);
    void deleteCoupon(UUID couponId);
    List<Coupon> getAllcoupons();
}
