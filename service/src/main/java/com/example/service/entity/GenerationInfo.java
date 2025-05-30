package com.example.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class GenerationInfo {
    private String seed;
    private Long results;
    private Long page;
    private String version;
}
