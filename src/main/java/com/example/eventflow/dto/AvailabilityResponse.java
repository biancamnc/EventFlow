package com.example.eventflow.dto;

import com.example.eventflow.model.Availability;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class AvailabilityResponse {

    private Long id;
    private Long providerId;
    private LocalDate date;
    private Availability.Status status;

    public static AvailabilityResponse fromEntity(Availability availability) {
        return new AvailabilityResponse(
                availability.getId(),
                availability.getProvider().getId(),
                availability.getDate(),
                availability.getStatus()
        );
    }
}
