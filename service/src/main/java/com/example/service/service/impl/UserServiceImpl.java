package com.example.service.service.impl;

import com.example.service.common.exception.custom.NotFoundException;
import com.example.service.entity.User;
import com.example.service.repository.UserRepository;
import com.example.service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findByUsername(String username) {
        return userRepository.findByLoginUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
