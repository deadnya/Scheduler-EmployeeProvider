package com.example.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "random_user_generations")
public class RandomUserGeneration {

    @Id
    @Column(length = 32)
    private String id;

    @OneToMany(
            mappedBy = "randomUserGeneration",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<User> users;

    @Embedded
    private GenerationInfo info;
}
