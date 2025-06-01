package com.example.service.mapper;

import checkpoint3.common.kafka.GenerationInfoDTO;
import checkpoint3.common.kafka.RandomUserGenerationDTO;
import checkpoint3.common.kafka.RoleType;
import checkpoint3.common.random.RandomUserResponse;
import com.example.service.entity.GenerationInfo;
import com.example.service.entity.RandomUserGeneration;
import com.example.service.entity.Role;
import org.mapstruct.Mapper;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RandomGenerationMapper {
    RandomUserGenerationDTO toDTO(RandomUserGeneration randomUserGeneration);

    GenerationInfo toEntity(checkpoint3.common.random.GenerationInfo generationInfo);

    default OffsetDateTime map(LocalDateTime localDateTime) {
        if (localDateTime == null) { return null; }
        return localDateTime.atOffset(ZoneOffset.UTC);
    }

    default LocalDateTime map(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) { return null; }
        return OffsetDateTime.now().toLocalDateTime();
    }

    default List<RoleType> mapRoles(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(role -> RoleType.valueOf(role.getRole().name()))
                .collect(Collectors.toList());
    }
}
