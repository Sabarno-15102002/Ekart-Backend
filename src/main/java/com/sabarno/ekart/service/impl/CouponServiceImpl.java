package com.sabarno.ekart.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Coupon;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.CartRepository;
import com.sabarno.ekart.repository.CouponRepository;
import com.sabarno.ekart.repository.UserRepository;
import com.sabarno.ekart.service.CouponService;

@Service
public class CouponServiceImpl implements CouponService{

    private final UserRepository userRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private CartRepository cartRepository;

    CouponServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Cart applyCoupon(String code, Double orderValue, User user) throws Exception {
        Coupon coupon = couponRepository.findByCode(code);
        Cart cart = cartRepository.findByUserId(user.getId());

        if(coupon == null) throw new Exception("Coupon Not Valid");
        if(user.getUsedCoupons().contains(coupon)) throw new Exception("Coupon Already Used");
        if(orderValue < coupon.getMinimumOrderValue()) throw new Exception("Only Valid for Orders above "+ coupon.getMinimumOrderValue());

        if(coupon.isActive() && 
            LocalDate.now().isAfter(coupon.getValidityStartDate()) && 
            LocalDate.now().isBefore(coupon.getValidityEndDate()))
        {
            user.getUsedCoupons().add(coupon);
            userRepository.save(user);
            Double discount = (cart.getTotalSellingPrice()*coupon.getDiscountPercentage())/100;
            cart.setTotalSellingPrice(cart.getTotalSellingPrice()-discount);
            cart.setCouponCode(code);
            return cartRepository.save(cart);
        }
        throw new Exception("Coupon not valid");
    }

    @Override
    public Cart removeCoupon(String code, User user) throws Exception {
        Coupon coupon = couponRepository.findByCode(code);
        if(coupon == null) throw new Exception("Coupon Not Valid");
        Cart cart = cartRepository.findByUserId(user.getId());
        Double discount = (cart.getTotalSellingPrice()*coupon.getDiscountPercentage())/100;
        cart.setTotalSellingPrice(cart.getTotalSellingPrice() + discount);
        user.getUsedCoupons().remove(coupon);
        userRepository.save(user);
        cart.setCouponCode(null);
        return cartRepository.save(cart);
    }

    @Override
    public Coupon findCouponById(UUID id) throws Exception {
        return couponRepository.findById(id).orElseThrow(() -> new Exception("Coupon Not Found"));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon createCoupon(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCoupon(UUID couponId) {
        couponRepository.deleteById(couponId);
    }

    @Override
    public List<Coupon> getAllcoupons() {
        return couponRepository.findAll();
    }

}
