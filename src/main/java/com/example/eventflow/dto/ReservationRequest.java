package com.example.eventflow.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ReservationRequest {

    @NotNull(message = "Provider is mandatory")
    private Long providerId;

    @NotNull(message = "Date is mandatory")
    @Future(message = "Date needs to be in the future")
    private LocalDate eventDate;
}
