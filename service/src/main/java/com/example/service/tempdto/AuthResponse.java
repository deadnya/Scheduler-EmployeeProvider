package com.example.service.tempdto;

public record AuthResponse(
        String accessToken,
        String refreshToken
) {}