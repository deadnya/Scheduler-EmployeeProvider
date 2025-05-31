package com.example.service.service;

import checkpoint3.common.api.CreateResponseDTO;
import checkpoint3.common.api.UserCreateDTO;
import checkpoint3.common.api.UserDTO;
import com.example.service.entity.User;

public interface UserService {
    User findByUsername(String username);
    UserDTO findByID(String id);
    CreateResponseDTO createUser(UserCreateDTO userCreateDTO);
}
