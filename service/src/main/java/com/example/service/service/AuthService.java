package com.example.service.service;

import com.example.service.entity.User;
import com.example.service.tempdto.AuthResponse;
import com.example.service.tempdto.LoginRequest;
import com.example.service.tempdto.RefreshRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshRequest request);
}
