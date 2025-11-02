package com.sabarno.ekart.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.config.JwtProvider;
import com.sabarno.ekart.entity.Address;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.exception.SellerException;
import com.sabarno.ekart.repository.AddressRepository;
import com.sabarno.ekart.repository.SellerRepository;
import com.sabarno.ekart.service.SellerService;
import com.sabarno.ekart.utility.AccountStatus;
import com.sabarno.ekart.utility.USER_ROLE;

@Service
public class SellerServiceImpl implements SellerService{

    @Autowired
    private SellerRepository sellerRepository;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AddressRepository addressRepository;

    @Override
    public Seller getSellerProfile(String token) {
        String email = jwtProvider.getEmailFromJwtToken(token);
        return this.getSellerByEmail(email);
    }

    @Override
    public Seller createSeller(Seller seller) {
        Seller existingSeller = sellerRepository.findByEmail(seller.getEmail());
        if(existingSeller != null) {
            throw new RuntimeException("Seller already exists with email: " + seller.getEmail());
        }

        Address savedAddress = addressRepository.save(seller.getPickUpAddress());
        Seller newSeller = new Seller();
        newSeller.setSellerName(seller.getSellerName());
        newSeller.setEmail(seller.getEmail());
        newSeller.setPassword(passwordEncoder.encode(seller.getPassword()));
        newSeller.setMobileNumber(seller.getMobileNumber());
        newSeller.setGSTIN(seller.getGSTIN());
        newSeller.setRole(USER_ROLE.ROLE_SELLER);
        newSeller.setPickUpAddress(savedAddress);
        newSeller.setBankDetails(seller.getBankDetails());
        newSeller.setBankDetails(seller.getBankDetails());

        return sellerRepository.save(newSeller);
    }

    @Override
    public Seller getSellerById(UUID sellerId) throws SellerException {
        return sellerRepository.findById(sellerId)
                .orElseThrow(() -> new SellerException("Seller not found with id: " + sellerId));
    }

    @Override
    public Seller getSellerByEmail(String email) {
        Seller seller = sellerRepository.findByEmail(email);
        if(seller == null) {
            throw new RuntimeException("Seller not found with email: " + email);
        }
        return seller;
    }

    @Override
    public Seller updateSeller(UUID sellerId, Seller seller) throws SellerException {
        Seller existingSeller = this.getSellerById(sellerId);
        if(seller.getSellerName() != null) {
            existingSeller.setSellerName(seller.getSellerName());
        }
        if(seller.getMobileNumber() != null) {
            existingSeller.setMobileNumber(seller.getMobileNumber());
        }
        if(seller.getGSTIN() != null) {
            existingSeller.setGSTIN(seller.getGSTIN());
        }
        if(seller.getBusinessDetails() != null){
            if(seller.getBusinessDetails().getBusinessName() != null) {
                existingSeller.getBusinessDetails().setBusinessName(seller.getBusinessDetails().getBusinessName());
            }
            if(seller.getBusinessDetails().getBusinessAddress() != null) {
                existingSeller.getBusinessDetails().setBusinessAddress(seller.getBusinessDetails().getBusinessAddress());
            }
        }
        if(seller.getBankDetails() != null) {
            if(seller.getBankDetails().getAccountNumber() != null) {
                existingSeller.getBankDetails().setAccountNumber(seller.getBankDetails().getAccountNumber());
            }
            if(seller.getBankDetails().getIFSCCode() != null) {
                existingSeller.getBankDetails().setIFSCCode(seller.getBankDetails().getIFSCCode());
            }
            if(seller.getBankDetails().getAccountHolderName() != null) {
                existingSeller.getBankDetails().setAccountHolderName(seller.getBankDetails().getAccountHolderName());
            }
        }
        
        if(seller.getPickUpAddress() != null) {
            if(seller.getPickUpAddress().getAddress() != null) {
                existingSeller.getPickUpAddress().setAddress(seller.getPickUpAddress().getAddress());
            }
            if(seller.getPickUpAddress().getCity() != null) {
                existingSeller.getPickUpAddress().setCity(seller.getPickUpAddress().getCity());
            }
            if(seller.getPickUpAddress().getState() != null) {
                existingSeller.getPickUpAddress().setState(seller.getPickUpAddress().getState());
            }
            if(seller.getPickUpAddress().getPinCode() != null) {
                existingSeller.getPickUpAddress().setPinCode(seller.getPickUpAddress().getPinCode());
            }
            if(seller.getPickUpAddress().getLocality() != null) {
                existingSeller.getPickUpAddress().setLocality(seller.getPickUpAddress().getLocality());
            }
            if(seller.getPickUpAddress().getMobileNumber() != null) {
                existingSeller.getPickUpAddress().setMobileNumber(seller.getPickUpAddress().getMobileNumber());
            }
            addressRepository.save(existingSeller.getPickUpAddress());
        }

        return sellerRepository.save(existingSeller);
    }

    @Override
    public void deleteSeller(UUID sellerId) throws SellerException {
        Seller existingSeller = this.getSellerById(sellerId);
        sellerRepository.delete(existingSeller);
    }

    @Override
    public List<Seller> getAllSellers(AccountStatus status) {
        return sellerRepository.findByAccountStatus(status);
    }

    @Override
    public Seller updateSellerAccountStatus(UUID sellerId, AccountStatus status) throws SellerException {
        Seller existingSeller = this.getSellerById(sellerId);
        existingSeller.setAccountStatus(status);
        return sellerRepository.save(existingSeller);
    }

    @Override
    public Seller verifySellerEmail(String email, String otp) throws SellerException {
        Seller seller = this.getSellerByEmail(email);
        seller.setEmailVerified(true);
        return sellerRepository.save(seller);
    }

}
