package com.sabarno.ekart.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Product;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.entity.Wishlist;
import com.sabarno.ekart.service.ProductService;
import com.sabarno.ekart.service.UserService;
import com.sabarno.ekart.service.WishlistService;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    @Autowired
    private WishlistService wishlistService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @GetMapping()
    public ResponseEntity<Wishlist> getWishlistByUserId(
        @RequestHeader("Authorization") String jwt
    ) throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Wishlist wishlist = wishlistService.getWishlistByUserId(user);
        return new ResponseEntity<>(wishlist, HttpStatus.OK);
    }

    @PostMapping("/add-product/{productid}")
    public ResponseEntity<Wishlist> addProductToWishlist(
        @RequestHeader("Authorization") String jwt,
        @PathVariable UUID productid
    )  throws Exception{
        User user = userService.getUserByJwtToken(jwt);
        Product product = productService.getProductById(productid);
        Wishlist wishlist = wishlistService.addProductToWishlist(user, product);
        return new ResponseEntity<>(wishlist, HttpStatus.OK);
    }
}
