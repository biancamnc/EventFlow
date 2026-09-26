package com.example.eventflow.controller;

import com.example.eventflow.dto.ReservationHistoryResponse;
import com.example.eventflow.dto.ReservationRequest;
import com.example.eventflow.dto.ReservationResponse;
import com.example.eventflow.model.User;
import com.example.eventflow.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();
        ReservationResponse response = reservationService.createReservation(currentUser.getEmail(), request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        reservationService.cancelReservation(id, currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ReservationResponse> approve(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        requireAdmin(currentUser);
        return ResponseEntity.ok(reservationService.approveReservation(id, currentUser));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ReservationResponse> reject(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        requireAdmin(currentUser);
        return ResponseEntity.ok(reservationService.rejectReservation(id, currentUser));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReservationResponse>> myReservations(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(reservationService.getMyReservations(currentUser.getEmail()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ReservationResponse>> pending(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        requireAdmin(currentUser);
        return ResponseEntity.ok(reservationService.getPendingReservations());
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<ReservationHistoryResponse>> history(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getHistory(id));
    }

    private void requireAdmin(User user) {
        if (user.getRole() != User.Role.ADMIN) {
            throw new IllegalStateException("Just administrators can make this action");
        }
    }
}
