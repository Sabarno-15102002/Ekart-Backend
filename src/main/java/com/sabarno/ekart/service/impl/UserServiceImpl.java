package com.sabarno.ekart.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.config.JwtProvider;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.repository.UserRepository;
import com.sabarno.ekart.service.UserService;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtProvider jwtProvider;

    

    @Override
    public User getUserByEmail(String email) throws Exception {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new Exception("User not found with email: " + email);
        }
        return user;
    }

    @Override
    public User getUserByJwtToken(String token) throws Exception {
        String email = jwtProvider.getEmailFromJwtToken(token);
        return this.getUserByEmail(email);
    }

}
