package com.example.eventflow.repository;

import com.example.eventflow.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClientId(Long clientId);
    List<Reservation> findByProviderId(Long providerId);
    List<Reservation> findByStatus(Reservation.Status status);

    Optional<Reservation> findByProviderIdAndEventDate(Long providerId, java.time.LocalDate eventDate);
}
