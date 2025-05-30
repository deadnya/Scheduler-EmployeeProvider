package com.example.service.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "users")
public class User implements UserDetails {

    public enum Gender {
        FEMALE("female"),
        MALE("male");

        private final String value;

        Gender(String value) {
            this.value = value;
        }

        @JsonValue
        public String getValue() {
            return value;
        }

        @JsonCreator
        public static Gender getItem(String value) {
            for (Gender item : values()) {
                if (Objects.equals(item.getValue(), value)) {
                    return item;
                }
            }

            if (value != null) throw new IllegalArgumentException(String.format("Invalid enum value: %s", value));
            return null;
        }
    }

    @Id
    @Column(length = 32)
    private String id;

    @ManyToOne
    @JoinColumn(name="random_user_generation_id", nullable = false)
    private RandomUserGeneration randomUserGeneration;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @Column(name = "gender")
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "title", column = @Column(name = "title")),
            @AttributeOverride(name = "first", column = @Column(name = "first_name")),
            @AttributeOverride(name = "last", column = @Column(name = "last_name"))
    })
    private Name name;

    @Embedded
    private Location location;

    @Column(name = "email")
    private String email;

    @Embedded
    private Login login;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "date", column = @Column(name = "dob_date")),
            @AttributeOverride(name = "age", column = @Column(name = "dob_age"))
    })
    private YearsPassed dob;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "date", column = @Column(name = "registered_date")),
            @AttributeOverride(name = "age", column = @Column(name = "registered_age"))
    })
    private YearsPassed registered;

    @Column(name = "phone")
    private String phone;

    @Column(name = "cell")
    private String cell;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "userid_name")),
            @AttributeOverride(name = "value", column = @Column(name = "userid_value"))
    })
    private UserID userId;

    @Embedded
    private Picture picture;

    @Column(name = "nat")
    private String nat;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getRole().name()))
                .collect(Collectors.toList());
    }

    @Override public String getPassword() { return login != null ? login.getPassword() : null; }
    @Override public String getUsername() { return login != null ? login.getUsername() : null; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
