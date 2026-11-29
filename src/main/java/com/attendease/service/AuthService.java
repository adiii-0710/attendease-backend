package com.attendease.service;

import com.attendease.dto.CurrentUserResponse;
import com.attendease.dto.LoginRequest;
import com.attendease.dto.TokenResponse;
import com.attendease.repository.AppUserRepository;
import com.attendease.security.JwtTokenService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwords;
    private final JwtTokenService tokens;

    public AuthService(AppUserRepository users, PasswordEncoder passwords, JwtTokenService tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        var user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(candidate -> candidate.isActive() && passwords.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Email or password is incorrect."));
        var issued = tokens.issue(user);
        return new TokenResponse(issued.value(), "Bearer", issued.expiresAt(), CurrentUserResponse.from(user));
    }
}
