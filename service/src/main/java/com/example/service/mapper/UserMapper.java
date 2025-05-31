package com.example.service.mapper;

import checkpoint3.common.api.*;
import com.example.service.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "roles", source = "user.roles")
    UserDTO toDTO(User user);

    @Mapping(target = "roles", ignore = true)
    User toUser(UserCreateDTO userCreateDTO);

    NameDTO toDTO(Name name);
    LocationDTO toDTO(Location location);
    StreetDTO toDTO(Street street);
    CoordinatesDTO toDTO(Coordinates coordinates);
    TimezoneDTO toDTO(Timezone timezone);
    LoginDTO toDTO(Login login);
    YearsPassedDTO toDTO(YearsPassed yearsPassed);
    UserIDDTO toDTO(UserID userID);
    PictureDTO toDTO(Picture picture);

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
