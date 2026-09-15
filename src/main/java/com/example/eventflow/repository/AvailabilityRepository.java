package com.example.eventflow.repository;

import com.example.eventflow.model.Availability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByProviderId(Long providerId);

    Optional<Availability> findByProviderIdAndDate(Long providerId, LocalDate date);
}
