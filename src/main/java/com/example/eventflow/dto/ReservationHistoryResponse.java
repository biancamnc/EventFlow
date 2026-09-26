package com.example.eventflow.dto;

import com.example.eventflow.model.ReservationHistory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class ReservationHistoryResponse {

    private ReservationHistory.Action action;
    private String performedByName;
    private LocalDateTime actionTime;

    public static ReservationHistoryResponse fromEntity(ReservationHistory history) {
        return new ReservationHistoryResponse(
                history.getAction(),
                history.getPerformedBy() != null ? history.getPerformedBy().getName() : "Sistem",
                history.getActionTime()
        );
    }
}
