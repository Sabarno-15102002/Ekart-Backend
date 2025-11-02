package com.sabarno.ekart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sabarno.ekart.request.LoginRequest;
import com.sabarno.ekart.request.SignUpRequest;
import com.sabarno.ekart.response.AuthResponse;
import com.sabarno.ekart.service.AuthService;
import com.sabarno.ekart.utility.USER_ROLE;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(@RequestBody SignUpRequest request){
        String token = authService.createUser(request);
        if(token.equals("User already exists")) {
            AuthResponse response = new AuthResponse();
            response.setMessage(token);
            return ResponseEntity.status(400).body(response);
        }
        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setMessage("User created successfully");
        response.setRole(USER_ROLE.ROLE_CUSTOMER);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/sendotp")
    public ResponseEntity<String> sendOtpHandler(@RequestBody String email) throws Exception{
        authService.sendLoginOtp(email, USER_ROLE.ROLE_CUSTOMER);
        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> loginHandler(@RequestBody LoginRequest request){
        AuthResponse response = authService.loginUser(request);
        if(response.getToken() == null) {
            return ResponseEntity.status(400).body(response);
        }
        return ResponseEntity.ok(response);
    }
}
