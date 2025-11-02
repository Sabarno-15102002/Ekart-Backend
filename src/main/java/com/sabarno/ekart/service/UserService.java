package com.sabarno.ekart.service;

import com.sabarno.ekart.entity.User;

public interface UserService {
    User getUserByEmail(String email) throws Exception;
    User getUserByJwtToken(String token) throws Exception;
}
