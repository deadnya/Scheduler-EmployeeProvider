package com.example.service.service;

import checkpoint3.common.api.AuthResponseDTO;
import checkpoint3.common.api.LoginRequestDTO;
import checkpoint3.common.api.RefreshRequestDTO;

public interface AuthService {
    AuthResponseDTO login(LoginRequestDTO request);
    AuthResponseDTO refresh(RefreshRequestDTO request);
}
