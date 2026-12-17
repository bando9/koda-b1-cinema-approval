package com.koda.kodaticket.auth.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.koda.kodaticket.auth.models.AppUser;

import lombok.Getter;

@Getter
public class StorePrincipal extends User {
    private final Long userId;
    private final List<String> roleCodes;

    public StorePrincipal(AppUser user) {
        super(user.getEmail(), user.getPasswordHash(),
                user.isEnabled(), true, true, true, user.roleCodes().stream()
                        .map(code -> new SimpleGrantedAuthority("ROLE_" + code)).toList());
        this.userId = user.getId();
        this.roleCodes = user.roleCodes();
    }
}
