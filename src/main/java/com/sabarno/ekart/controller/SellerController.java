package com.sabarno.ekart.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.SellerReport;
import com.sabarno.ekart.entity.VerificationCode;
import com.sabarno.ekart.exception.SellerException;
import com.sabarno.ekart.repository.VerificationCodeRepository;
import com.sabarno.ekart.request.LoginRequest;
import com.sabarno.ekart.response.AuthResponse;
import com.sabarno.ekart.service.AuthService;
import com.sabarno.ekart.service.EmailService;
import com.sabarno.ekart.service.SellerReportService;
import com.sabarno.ekart.service.SellerService;
import com.sabarno.ekart.utility.AccountStatus;
import com.sabarno.ekart.utility.OtpUtil;

import jakarta.mail.MessagingException;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {

    @Autowired
    private SellerService sellerService;

    @Autowired
    private AuthService authService;

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private SellerReportService sellerReportService;

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> loginSeller(@RequestBody LoginRequest request){
        String email = request.getEmail();
        String otp = request.getOtp();

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(email);

        if(verificationCode == null || !verificationCode.getOtp().equals(otp)) {
            AuthResponse response = new AuthResponse();
            response.setMessage("Invalid OTP");

            return ResponseEntity.status(401).body(response);
        }

        request.setEmail("seller_" + email);
        AuthResponse response = authService.loginUser(request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/verify/{otp}")
    public ResponseEntity<Seller> verifySellerEmail(@PathVariable String otp) throws SellerException{
        VerificationCode verificationCode = verificationCodeRepository.findByOtp(otp);

        if(verificationCode == null || !verificationCode.getOtp().equals(otp)){
            throw new SellerException("Invalid OTP");
        }

        Seller seller = sellerService.verifySellerEmail(verificationCode.getEmail(), otp);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Seller> createSeller(@RequestBody Seller seller) throws SellerException, MessagingException{
        Seller createdSeller = sellerService.createSeller(seller);

        String otp = OtpUtil.generateOtp();

        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setEmail(seller.getEmail());
        verificationCode.setOtp(otp);
        verificationCodeRepository.save(verificationCode);

        String subject = "Verify your email for Ekart Seller Account";
        String text = "Welcome to Ekart! Please verify your email using link below: \n";
        String frontendLink = "http://localhost:3000/seller/verify/";

        emailService.sendVerificationOtpEmail(seller.getEmail(), otp, subject, text + frontendLink);
        return new ResponseEntity<>(createdSeller, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public Seller getSellerById(@PathVariable("id") UUID id) throws SellerException{
        Seller seller = sellerService.getSellerById(id);
        return seller;
    }

    @GetMapping("/profile")
    public ResponseEntity<Seller> getSellerProfile(@RequestHeader("Authorization") String token){
        Seller seller = sellerService.getSellerProfile(token);
        return new ResponseEntity<>(seller, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<Seller>> getAllSellers(@RequestParam(required = false) AccountStatus status){
        List<Seller> sellers = sellerService.getAllSellers(status);
        return new ResponseEntity<>(sellers, HttpStatus.OK);
    }

    @PatchMapping
    public ResponseEntity<Seller> updateSeller(
        @RequestHeader("Authorization") String token, 
        @RequestBody Seller seller) throws SellerException{

        Seller profile = sellerService.getSellerProfile(token);
        Seller updatedSeller = sellerService.updateSeller(profile.getId(), seller);
        return new ResponseEntity<>(updatedSeller, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeller(@PathVariable("id") UUID id) throws SellerException{
        sellerService.deleteSeller(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/report")
    public ResponseEntity<SellerReport> getSellerReport(
        @RequestHeader("Authorization") String jwt
    ){
        Seller seller = sellerService.getSellerProfile(jwt);
        SellerReport sellerReport = sellerReportService.getSellerReport(seller);
        return new ResponseEntity<>(sellerReport, HttpStatus.OK);
    }
}