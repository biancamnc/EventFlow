package com.example.eventflow.dto;

import com.example.eventflow.model.Availability;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AvailabilityRequest {

    @NotNull(message = "The date is mandatory")
    @Future(message = "The date needs to be in the future")
    private LocalDate date;

    @NotNull(message = "The status is mandatory")
    private Availability.Status status;
}
