package com.talentanusa.api.modules.identity.security;

import com.talentanusa.api.modules.identity.domain.Account;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class AccountPrincipal implements UserDetails {

    private final UUID accountId;
    private final String email;
    private final String fullName;
    private final String passwordHash;
    private final boolean active;
    private final List<SimpleGrantedAuthority> authorities;

    public AccountPrincipal(Account account) {
        this.accountId = account.getId();
        this.email = account.getEmail();
        this.fullName = account.getFullName();
        this.passwordHash = account.getPasswordHash();
        this.active = account.isActive();
        this.authorities = account.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getCode().name()))
                .toList();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}

