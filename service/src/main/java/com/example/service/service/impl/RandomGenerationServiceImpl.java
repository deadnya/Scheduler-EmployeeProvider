package com.example.service.service.impl;

import checkpoint3.common.api.CreateResponseDTO;
import com.example.service.common.exception.custom.BadRequestException;
import com.example.service.common.exception.custom.InternalServerError;
import com.example.service.common.security.JwtTokenService;
import com.example.service.entity.GenerationInfo;
import com.example.service.entity.RandomUserGeneration;
import com.example.service.entity.Role;
import com.example.service.entity.User;
import com.example.service.mapper.RandomGenerationMapper;
import com.example.service.mapper.UserMapper;
import com.example.service.repository.RandomGenerationRepository;
import com.example.service.repository.RoleRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.KafkaService;
import com.example.service.service.RandomGenerationService;
import com.example.service.service.UUIDService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Service implementation for managing random user generations and their persistence.
 * <p>
 * This service handles the creation of random user generations, including:
 * <ul>
 *   <li>Generation entity creation and persistence</li>
 *   <li>User entity processing and role assignment</li>
 *   <li>Kafka event publishing for new generations</li>
 *   <li>UUID generation for entities</li>
 * </ul>
 * </p>
 *
 * <p>The service ensures transactional integrity when creating new generations
 * and their associated users, with proper error handling and logging.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class RandomGenerationServiceImpl implements RandomGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(RandomGenerationServiceImpl.class);

    private final RandomGenerationRepository randomGenerationRepository;
    private final UUIDService uuidService;
    private final KafkaService kafkaService;
    private final RandomGenerationMapper randomGenerationMapper;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Value("${app.kafka.topics.employee.name}")
    private String employeeTopicName;

    @Override
    @Transactional
    public CreateResponseDTO createGeneration(List<User> users, GenerationInfo generationInfo) {

        var randomGeneration = new RandomUserGeneration();
        randomGeneration.setId(uuidService.getRandomUUID());
        randomGeneration.setUsers(users);
        randomGeneration.setInfo(generationInfo);

        randomGeneration.setUsers(new ArrayList<>());

        for (var user : users) {
            user.setRandomUserGeneration(randomGeneration);
            randomGeneration.getUsers().add(user);

            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                var userRole = roleRepository.findByRole(Role.RoleType.USER).orElseThrow(
                        () -> new InternalServerError("Default role USER not found")
                );

                var userRoles = new HashSet<Role>();
                userRoles.add(userRole);

                user.setRoles(userRoles);
            }

            if (user.getId() == null) {
                user.setId(user.getLogin().getUuid().replace("-", ""));
            }

            logger.info("User created: {}", userMapper.toDTO(user));
        }

        randomGenerationRepository.save(randomGeneration);

        kafkaService.send(employeeTopicName, randomGenerationMapper.toDTO(randomGeneration));

        return new CreateResponseDTO().id(randomGeneration.getId());
    }
}
