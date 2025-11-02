package com.sabarno.ekart.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sabarno.ekart.config.JwtProvider;
import com.sabarno.ekart.entity.Cart;
import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.User;
import com.sabarno.ekart.entity.VerificationCode;
import com.sabarno.ekart.repository.CartRepository;
import com.sabarno.ekart.repository.SellerRepository;
import com.sabarno.ekart.repository.UserRepository;
import com.sabarno.ekart.repository.VerificationCodeRepository;
import com.sabarno.ekart.request.LoginRequest;
import com.sabarno.ekart.request.SignUpRequest;
import com.sabarno.ekart.response.AuthResponse;
import com.sabarno.ekart.service.AuthService;
import com.sabarno.ekart.service.EmailService;
import com.sabarno.ekart.utility.OtpUtil;
import com.sabarno.ekart.utility.USER_ROLE;

@Service
public class AuthServiceImpl implements AuthService{

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private VerificationCodeRepository verificationCodeRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CustomUserServiceImpl customUserService;

    @Autowired
    private SellerRepository sellerRepository;

    @Override
    public String createUser(SignUpRequest request) {

        VerificationCode code = verificationCodeRepository.findByEmail(request.getEmail());
        if(code == null || !code.getOtp().equals(request.getOtp())) {
            return "Invalid OTP";
        }

        User user = userRepository.findByEmail(request.getEmail());
        if(user != null) {
            return "User already exists";
        }
        user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setRole(USER_ROLE.ROLE_CUSTOMER);
        user.setPassword(passwordEncoder.encode(request.getOtp()));

        user = userRepository.save(user);

        Cart cart = new Cart();
        cart.setUser(user);
        cartRepository.save(cart);

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_CUSTOMER.toString()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);


        return jwtProvider.generateToken(authentication);
    }


    @Override
    public void sendLoginOtp(String email, USER_ROLE role) throws Exception {
        String SIGNIN_KEY = "signin_";
        if(email.startsWith(SIGNIN_KEY)){
            email = email.substring(SIGNIN_KEY.length());
            if(role == USER_ROLE.ROLE_SELLER) {
                Seller seller = sellerRepository.findByEmail(email);
                if(seller == null) {
                    throw new RuntimeException("Seller not found");
                }
            } else {
                User user = userRepository.findByEmail(email);
                if(user == null) {
                    throw new RuntimeException("User not found");
                }
            }
        }
        VerificationCode isExist = verificationCodeRepository.findByEmail(email);
        if(isExist != null) {
            verificationCodeRepository.delete(isExist);
        }

        String otp = OtpUtil.generateOtp();
        VerificationCode code = new VerificationCode();
        code.setEmail(email);
        code.setOtp(otp);
        verificationCodeRepository.save(code);

        String subject = "Your Login OTP for Ekart";
        String text = "Your One Time Password (OTP) for login is: " + otp + ". It is valid for 10 minutes. If you did not request this, please ignore this email.";

        
        emailService.sendVerificationOtpEmail(email, otp, subject, text);
    
    }


    @Override
    public AuthResponse loginUser(LoginRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp();

        Authentication authentication = authenticate(email,otp);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtProvider.generateToken(authentication);

        AuthResponse response = new AuthResponse();
        response.setToken(token);
        response.setMessage("Login successful");

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String role = authorities.isEmpty()? null: authorities.iterator().next().getAuthority();
        response.setRole(USER_ROLE.valueOf(role));
        return response;
    }


    private Authentication authenticate(String email, String otp) {
        UserDetails userDetails = customUserService.loadUserByUsername(email);
        if(userDetails == null) {
            throw new BadCredentialsException("Invalid email");
        }
        String SELLER_PREFIX = "seller_";
        if(email.startsWith(SELLER_PREFIX)) {
            email = email.substring(SELLER_PREFIX.length());
        }
        VerificationCode code = verificationCodeRepository.findByEmail(email);
        if(code == null || !code.getOtp().equals(otp)) {
            throw new BadCredentialsException("Invalid OTP");
        }

        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }

}
