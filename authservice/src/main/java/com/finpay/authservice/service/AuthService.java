package com.finpay.authservice.service;

import com.finpay.authservice.dto.AuthResponse;
import com.finpay.authservice.dto.LoginRequest;
import com.finpay.authservice.dto.RegisterRequest;
import com.finpay.authservice.model.User;
import com.finpay.authservice.repository.UserRepository;
import com.finpay.authservice.security.JwtService;
import com.finpay.authservice.security.UserDetailsServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;
    private final UserDetailsServiceImpl userDetailsService;

    public AuthService(UserRepository users, PasswordEncoder passwords,
                       AuthenticationManager authenticationManager, JwtService jwt, UserDetailsServiceImpl userDetailsService) {
        this.users = users;
        this.passwords = passwords;
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public void register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        users.save(new User(request.name().trim(), email, passwords.encode(request.password())));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
//        UserDetails user = org.springframework.security.core.userdetails.User.withUsername(email)
//                .password("").authorities("ROLE_USER").build();
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(email);
        return new AuthResponse(jwt.generateToken(userDetails), "Bearer", jwt.getExpirationMillis() / 1000);
    }
}
