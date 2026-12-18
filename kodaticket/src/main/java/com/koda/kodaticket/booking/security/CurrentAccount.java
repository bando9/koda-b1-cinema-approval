package com.koda.kodaticket.booking.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.koda.kodaticket.auth.service.AccountService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CurrentAccount {
    private final AccountService accountService;

    public long requireAny(String... allowed) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.isAuthenticated() || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new AccessDeniedException("No authenticated JWT user found");
        }

        long id = Long.parseLong(jwt.getSubject());
        var active = accountService.findActive(id)
                .orElseThrow(() -> new AccessDeniedException("Access account denied"));

        for (String role : allowed) {
            if (active.roles().contains(role)
                    && auth.getAuthorities().stream().anyMatch(a -> ("ROLE_" + role).equals(a.getAuthority()))) {
                return id;
            }
        }
        throw new AccessDeniedException("Invalid user role");
    }
}
