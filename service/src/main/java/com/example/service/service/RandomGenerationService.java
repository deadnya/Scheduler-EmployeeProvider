package com.example.service.service;

import checkpoint3.common.api.CreateResponseDTO;
import com.example.service.entity.GenerationInfo;
import com.example.service.entity.User;
import org.apache.coyote.BadRequestException;

import javax.naming.directory.InvalidAttributesException;
import java.util.List;

public interface RandomGenerationService {
    CreateResponseDTO createGeneration(List<User> users, GenerationInfo generationInfo);
}
