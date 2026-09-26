package com.example.eventflow.dto;

import com.example.eventflow.model.Reservation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class ReservationResponse {

    private Long id;
    private Long providerId;
    private String providerName;
    private LocalDate eventDate;
    private Reservation.Status status;
    private LocalDateTime createdAt;

    public static ReservationResponse fromEntity(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getProvider().getId(),
                reservation.getProvider().getUser().getName(),
                reservation.getEventDate(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
