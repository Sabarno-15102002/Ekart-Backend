package com.sabarno.ekart.service;

import java.util.List;
import java.util.UUID;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.SellerException;
import com.sabarno.ekart.utility.AccountStatus;

public interface SellerService {

    Seller getSellerProfile(String token);
    Seller createSeller(Seller seller);
    Seller getSellerById(UUID sellerId) throws SellerException;
    Seller getSellerByEmail(String email);
    Seller updateSeller(UUID sellerId, Seller seller) throws SellerException;
    void deleteSeller(UUID sellerId) throws SellerException;
    List<Seller> getAllSellers(AccountStatus status);
    Seller updateSellerAccountStatus(UUID sellerId, AccountStatus status) throws SellerException;
    Seller verifySellerEmail(String email, String otp) throws SellerException;
}
