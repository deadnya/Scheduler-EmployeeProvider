package com.example.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "roles")
public class Role {

    public enum RoleType {
        ADMIN, USER
    }

    @Id
    @Column(name = "id", length = 32)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private RoleType role;
}
