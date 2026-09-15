package com.example.eventflow.repository;

import com.example.eventflow.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository extends JpaRepository<Provider, Long> {
    List<Provider> findByCategoryId(Long categoryId);

    Optional<Provider> findByUserId(Long userId);
}
