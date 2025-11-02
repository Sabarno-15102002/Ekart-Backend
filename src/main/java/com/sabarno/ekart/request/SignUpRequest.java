package com.sabarno.ekart.request;

import lombok.Data;

@Data
public class SignUpRequest {

    private String email;
    private String name;
    private String otp;
}
