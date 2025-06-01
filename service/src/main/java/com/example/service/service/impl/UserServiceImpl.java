package com.example.service.service.impl;

import checkpoint3.common.api.CreateResponseDTO;
import checkpoint3.common.api.RoleType;
import checkpoint3.common.api.UserCreateDTO;
import checkpoint3.common.api.UserDTO;
import com.example.service.common.exception.custom.BadRequestException;
import com.example.service.common.exception.custom.NotFoundException;
import com.example.service.entity.Role;
import com.example.service.entity.User;
import com.example.service.mapper.UserMapper;
import com.example.service.repository.RoleRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.RandomGenerationService;
import com.example.service.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Service implementation for user management operations.
 * <p>
 * This service handles core user-related business logic including:
 * <ul>
 *   <li>User retrieval by username or ID</li>
 *   <li>User creation with validation</li>
 *   <li>Role assignment and validation</li>
 *   <li>Name and username uniqueness checks</li>
 *   <li>Integration with random generation service</li>
 * </ul>
 * </p>
 *
 * <p>The service ensures data consistency through proper validation
 * and transactional boundaries where needed.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final RandomGenerationService randomGenerationService;

    @Override
    public User findByUsername(String username) {
        return userRepository.findByLoginUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public UserDTO findByID(String id) {
        return userRepository.customFindById(id).map(userMapper::toDTO)
                .orElseThrow(
                        () -> new NotFoundException(String.format("User with id: %s not found", id))
                );
    }

    @Override
    @Transactional
    public CreateResponseDTO createUser(UserCreateDTO userCreateDTO) {

        List<Role> roles = new ArrayList<>();
        for (var role : userCreateDTO.getRoles()) {
            var storedRole = roleRepository.findByRole(Role.RoleType.valueOf(role.getValue()))
                    .orElseThrow(() -> new BadRequestException(String.format("Role: %s not found", role.getValue())));
            roles.add(storedRole);
        }

        var storedUsers = userRepository.findByExactName(
                userCreateDTO.getName().getTitle(),
                userCreateDTO.getName().getFirst(),
                userCreateDTO.getName().getLast()
        );

        if (!storedUsers.isEmpty()) {
            throw new BadRequestException("One of the users is already in the system!");
        }

        var existingUsername = userRepository.findByLoginUsername(userCreateDTO.getLogin().getUsername());

        if (existingUsername.isPresent()) {
            throw new BadRequestException(String.format("User with username: %s already exists", userCreateDTO.getLogin().getUsername()));
        }

        var newUser = userMapper.toUser(userCreateDTO);
        newUser.setId(newUser.getLogin().getUuid().replace("-", ""));
        newUser.setRoles(new HashSet<>(roles));

        return randomGenerationService.createGeneration(List.of(newUser), null);
    }
}
