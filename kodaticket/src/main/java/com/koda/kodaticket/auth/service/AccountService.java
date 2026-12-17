package com.koda.kodaticket.auth.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaticket.auth.dtos.UserResponse;
import com.koda.kodaticket.auth.models.AppUser;
import com.koda.kodaticket.auth.repositories.AppUserRepository;
import com.koda.kodaticket.auth.repositories.RoleRepository;
import com.koda.kodaticket.auth.security.StorePrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final AppUserRepository users;
    private final RoleRepository roles;

    private String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse createCustomer(String email, String hash) {
        var customer = roles.findById("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException("Role CUstomer belum tersedia"));
        var account = new AppUser(normalize(email), hash, customer);
        var saved = users.saveAndFlush(account);
        return UserResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        var account = users.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("Credentials tidak valid"));
        return new StorePrincipal(account);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findActive(long id) {
        return users.findByIdAndEnabledTrue(id)
                .map(UserResponse::from);
    }

}
