package com.example.service.service.impl;

import com.example.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of Spring Security's UserDetailsService for loading user-specific data.
 * <p>
 * This service bridges the application's user repository with Spring Security's authentication
 * framework by providing user details needed for authentication and authorization.
 * </p>
 *
 * <p>Key responsibilities:
 * <ul>
 *   <li>Loading user details by username from the repository</li>
 *   <li>Translating repository results to Spring Security's UserDetails</li>
 *   <li>Handling user not found scenarios</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByLoginUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}
