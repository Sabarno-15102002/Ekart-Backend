package com.sabarno.ekart.request;

import com.sabarno.ekart.utility.USER_ROLE;

import lombok.Data;

@Data
public class LoginRequest {

    private String email;
    private String otp;
    private USER_ROLE role;
}
