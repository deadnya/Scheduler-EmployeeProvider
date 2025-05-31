package com.example.service.entity;

import checkpoint3.common.api.RoleType;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "roles")
public class Role {

    public enum RoleType {
        ADMIN("ADMIN"),
        USER("USER");

        private final String value;

        private RoleType(String value) {
            this.value = value;
        }

        @JsonValue
        public String getValue() {
            return this.value;
        }

        public String toString() {
            return String.valueOf(this.value);
        }

        @JsonCreator
        public static RoleType getItem(String value) {
            for (RoleType item : values()) {
                if (Objects.equals(item.getValue(), value)) {
                    return item;
                }
            }

            if (value != null) throw new IllegalArgumentException(String.format("Invalid enum value: %s", value));
            return null;
        }
    }

    @Id
    @Column(name = "id", length = 32)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private RoleType role;
}
