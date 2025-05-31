package com.example.service.repository;

import com.example.service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> customFindById(@Param("id") String id);

    Optional<User> findByLoginUsername(@Param("username") String username);

    @Query("SELECT u FROM User u " +
            "WHERE " +
            "  (u.name.title = :title OR (:title IS NULL AND u.name.title IS NULL)) " +
            "  AND (u.name.first = :first OR (:first IS NULL AND u.name.first IS NULL)) " +
            "  AND (u.name.last = :last OR (:last IS NULL AND u.name.last IS NULL))")
    List<User> findByExactName(
            @Param("title") String title,
            @Param("first") String first,
            @Param("last") String last
    );
}