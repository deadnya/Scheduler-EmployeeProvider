package com.example.service.service.impl;

import com.example.service.common.exception.custom.AuthException;
import com.example.service.common.security.JwtTokenService;
import com.example.service.entity.User;
import com.example.service.service.AuthService;
import com.example.service.service.UserService;
import com.example.service.tempdto.AuthResponse;
import com.example.service.tempdto.LoginRequest;
import com.example.service.tempdto.RefreshRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserService userService;

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        User user = userService.findByUsername(request.username());
        return issueTokens(user);
    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        String username = jwtTokenService.extractUsername(request.refreshToken());
        User user = userService.findByUsername(username);

        if (!jwtTokenService.isValidRefreshToken(request.refreshToken(), user)) {
            throw new AuthException("Invalid refresh token");
        }

        return issueAccessToken(user);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtTokenService.generateAccessToken(user);
        String refreshToken = jwtTokenService.generateRefreshToken(user);
        jwtTokenService.saveToken(user, accessToken, refreshToken);
        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    private AuthResponse issueAccessToken(User user) {
        String accessToken = jwtTokenService.generateAccessToken(user);
        return new AuthResponse(
                accessToken,
                null
        );
    }
}
