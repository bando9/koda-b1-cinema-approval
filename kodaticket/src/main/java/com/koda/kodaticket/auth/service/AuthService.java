package com.koda.kodaticket.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.koda.kodaticket.auth.dtos.LoginRequest;
import com.koda.kodaticket.auth.dtos.RegisterRequest;
import com.koda.kodaticket.auth.dtos.TokenResponse;
import com.koda.kodaticket.auth.dtos.UserResponse;
import com.koda.kodaticket.auth.security.StorePrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final AccountService accountService;
    private final AuthenticationManager manager;
    private final TokenService tokenService;

    public UserResponse register(RegisterRequest request) {
        var hash = passwordEncoder.encode(request.password());
        return accountService.createCustomer(request.email(), hash);
    }

    public TokenResponse login(LoginRequest request) {
        var attempt = UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password());
        var result = manager.authenticate(attempt);
        var principal = (StorePrincipal) result.getPrincipal();
        return tokenService.issue(principal);
    }
}
