package com.sabarno.ekart.service;

import jakarta.mail.MessagingException;

public interface EmailService {

    public void sendVerificationOtpEmail(String email, String otp, String subject, String text) throws MessagingException;
}
