package com.example.springSecurity.entity;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class UserPrinciple implements UserDetails {

    private final User user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("USER"));

//        if (user.getRoles() == null || user.getRoles().trim().isEmpty()) {
//            return List.of(new SimpleGrantedAuthority("USER"));
//        }
//        return Arrays.stream(user.getRoles().split(","))
//                .map(String::trim)
//                .filter(s -> !s.isEmpty())
//                .map(role -> new SimpleGrantedAuthority(role))
//                .collect(Collectors.toList());
    }

    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }
//        return UserDetails.super.isAccountNonExpired();

    @Override
    public String getUsername() {
        return user.getUsername();
    }
//        return UserDetails.super.isAccountNonLocked();

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
//        return UserDetails.super.isCredentialsNonExpired();

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
//        return UserDetails.super.isEnabled();

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
