package com.sabarno.ekart.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Coupon;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.response.ApiResponse;
import com.sabarno.ekart.service.CouponService;
import com.sabarno.ekart.service.UserService;

@RestController
@RequestMapping("/api")
public class AdminCouponController {

    @Autowired
    private CouponService couponService;

    @Autowired
    private UserService userService;


    @PostMapping("/apply")
    public ResponseEntity<Cart> applyCoupon(
        @RequestParam String apply,
        @RequestParam String code,
        @RequestParam Double orderValue,
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Cart cart;
        if(apply.equals("true")){
            cart = couponService.applyCoupon(code, orderValue, user);
        }
        else{
            cart = couponService.removeCoupon(code, user);
        }
        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @PostMapping("/admin/create")
    public ResponseEntity<Coupon> createCoupon(@RequestBody Coupon coupon){
        Coupon createdCoupon = couponService.createCoupon(coupon);
        return new ResponseEntity<>(createdCoupon, HttpStatus.CREATED);
    }

    @DeleteMapping("/admin/delete/{id}")
    public ResponseEntity<ApiResponse> deleteCoupon(@PathVariable UUID id){
        couponService.deleteCoupon(id);
        ApiResponse res = new ApiResponse();
        res.setMessage("Coupon deleted successfully");
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<Coupon>> findAllCoupons(){
        List<Coupon> coupons = couponService.getAllcoupons();
        return new ResponseEntity<>(coupons, HttpStatus.OK);
    }
}
