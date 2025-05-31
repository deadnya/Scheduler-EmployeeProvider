package com.example.service.repository;

import com.example.service.entity.RandomUserGeneration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RandomGenerationRepository extends JpaRepository<RandomUserGeneration, String> {
}
