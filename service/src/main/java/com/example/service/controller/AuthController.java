package com.example.service.controller;

import checkpoint3.common.api.AuthApi;
import checkpoint3.common.api.AuthResponseDTO;
import checkpoint3.common.api.LoginRequestDTO;
import checkpoint3.common.api.RefreshRequestDTO;
import com.example.service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    public ResponseEntity<AuthResponseDTO> authLoginPost(@Valid LoginRequestDTO loginRequestDTO) {
        return ResponseEntity.ok(authService.login(loginRequestDTO));
    }

    @Override
    public ResponseEntity<AuthResponseDTO> authRefreshPost(@Valid RefreshRequestDTO refreshRequestDTO) {
        return ResponseEntity.ok(authService.refresh(refreshRequestDTO));
    }
}