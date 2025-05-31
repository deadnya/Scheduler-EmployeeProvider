package com.example.service.service.impl;

import checkpoint3.common.api.CreateResponseDTO;
import com.example.service.common.exception.custom.BadRequestException;
import com.example.service.entity.GenerationInfo;
import com.example.service.entity.RandomUserGeneration;
import com.example.service.entity.User;
import com.example.service.repository.RandomGenerationRepository;
import com.example.service.repository.RoleRepository;
import com.example.service.repository.UserRepository;
import com.example.service.service.RandomGenerationService;
import com.example.service.service.UUIDService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.naming.directory.InvalidAttributesException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RandomGenerationServiceImpl implements RandomGenerationService {

    private final RandomGenerationRepository randomGenerationRepository;
    private final UserRepository userRepository;
    private final UUIDService uuidService;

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
        }

        randomGenerationRepository.save(randomGeneration);

        return new CreateResponseDTO().id(randomGeneration.getId());
    }
}
