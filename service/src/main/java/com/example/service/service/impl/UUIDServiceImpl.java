package com.example.service.service.impl;

import com.example.service.service.UUIDService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UUIDServiceImpl implements UUIDService {
    @Override
    public String getRandomUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
