package com.example.service.service.impl;

import checkpoint3.common.api.AuthResponseDTO;
import checkpoint3.common.api.LoginRequestDTO;
import checkpoint3.common.api.RefreshRequestDTO;
import com.example.service.common.exception.custom.AuthException;
import com.example.service.common.security.JwtTokenService;
import com.example.service.entity.User;
import com.example.service.service.AuthService;
import com.example.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

/**
 * Implementation of authentication service handling user login and token refresh operations.
 * <p>
 * This service provides core authentication functionality including:
 * <ul>
 *   <li>User authentication with credentials</li>
 *   <li>JWT token generation and issuance</li>
 *   <li>Refresh token validation and access token renewal</li>
 *   <li>Token persistence management</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserService userService;

    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userService.findByUsername(request.getUsername());
        return issueTokens(user);
    }

    @Override
    public AuthResponseDTO refresh(RefreshRequestDTO request) {

        String username = jwtTokenService.extractUsername(request.getRefreshToken());
        User user = userService.findByUsername(username);

        if (!jwtTokenService.isValidRefreshToken(request.getRefreshToken(), user)) {
            throw new AuthException("Invalid refresh token");
        }

        return issueAccessToken(user);
    }

    private AuthResponseDTO issueTokens(User user) {
        String accessToken = jwtTokenService.generateAccessToken(user);
        String refreshToken = jwtTokenService.generateRefreshToken(user);
        jwtTokenService.saveToken(user, accessToken, refreshToken);

        var response = new AuthResponseDTO();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);

        return response;
    }

    private AuthResponseDTO issueAccessToken(User user) {
        String accessToken = jwtTokenService.generateAccessToken(user);

        var response = new AuthResponseDTO();
        response.setAccessToken(accessToken);

        return response;
    }
}
