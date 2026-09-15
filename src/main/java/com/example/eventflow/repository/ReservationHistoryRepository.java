package com.example.eventflow.repository;

import com.example.eventflow.model.ReservationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationHistoryRepository extends JpaRepository<ReservationHistory, Long>{
    List<ReservationHistory> findByReservationIdOrderByActionTimeAsc(Long reservationId);
}
