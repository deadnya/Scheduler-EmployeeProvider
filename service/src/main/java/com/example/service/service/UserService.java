package com.example.service.service;

import com.example.service.entity.User;

public interface UserService {
    User findByUsername(String username);
}
