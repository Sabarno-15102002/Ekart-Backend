package com.sabarno.ekart.service;

import com.sabarno.ekart.request.LoginRequest;
import com.sabarno.ekart.request.SignUpRequest;
import com.sabarno.ekart.response.AuthResponse;
import com.sabarno.ekart.utility.USER_ROLE;

public interface AuthService {
    
    String createUser(SignUpRequest request);
    void sendLoginOtp(String email, USER_ROLE role) throws Exception;
    AuthResponse loginUser(LoginRequest request);
}