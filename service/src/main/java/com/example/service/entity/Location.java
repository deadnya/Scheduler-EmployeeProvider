package com.example.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Embeddable
public class Location {

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "street_name")),
            @AttributeOverride(name = "number", column = @Column(name = "street_number")),
    })
    private Street street;
    private String city;
    private String state;
    private String country;
    private Integer postcode;
    @Embedded
    private Coordinates coordinates;
    @Embedded
    private Timezone timezone;
}
