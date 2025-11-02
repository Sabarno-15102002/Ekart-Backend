package com.sabarno.ekart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sabarno.ekart.entity.VerificationCode;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, UUID>{
    VerificationCode findByEmail(String email);

    VerificationCode findByOtp(String otp);
}
