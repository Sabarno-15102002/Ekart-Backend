package com.sabarno.ekart.controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.SellerException;
import com.sabarno.ekart.service.SellerService;
import com.sabarno.ekart.utility.AccountStatus;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private SellerService sellerService;


    @PatchMapping("/seller/{id}/status/{status}")
    public ResponseEntity<Seller> updateSellerStatus(
        @PathVariable UUID id,
        @PathVariable AccountStatus status
    ) throws SellerException{
        Seller seller = sellerService.updateSellerAccountStatus(id, status);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }
}
