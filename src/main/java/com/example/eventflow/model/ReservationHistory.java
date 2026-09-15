package com.example.eventflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservation_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Action action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @Column(name = "action_time", nullable = false, updatable = false)
    private LocalDateTime actionTime;

    @PrePersist
    protected void onCreate() {
        this.actionTime = LocalDateTime.now();
    }

    public enum Action {
        CREATED, APPROVED, REJECTED, CANCELLED
    }
}