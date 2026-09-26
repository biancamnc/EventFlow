package com.example.eventflow.service;

import com.example.eventflow.dto.ReservationHistoryResponse;
import com.example.eventflow.dto.ReservationRequest;
import com.example.eventflow.dto.ReservationResponse;
import com.example.eventflow.exception.ReservationConflictException;
import com.example.eventflow.exception.ResourceNotFoundException;
import com.example.eventflow.model.*;
import com.example.eventflow.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationHistoryRepository historyRepository;
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReservationService(ReservationRepository reservationRepository,
                              ReservationHistoryRepository historyRepository,
                              ProviderRepository providerRepository,
                              UserRepository userRepository,
                              NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.historyRepository = historyRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReservationResponse createReservation(String clientEmail, ReservationRequest request) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if(client.getRole() != User.Role.CLIENT) {
            throw new IllegalStateException("Just clients can make reservations");
        }

        Provider provider = providerRepository.findById(request.getProviderId())
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setProvider(provider);
        reservation.setEventDate(request.getEventDate());
        reservation.setStatus(Reservation.Status.PENDING);

        Reservation saved;
        try {
            saved = reservationRepository.save(reservation);
        } catch(DataIntegrityViolationException ex) {
            throw new ReservationConflictException(
                    "This day was just selected by another person. Please choose another date."
            );
        }

        logHistory(saved, ReservationHistory.Action.CREATED, client);

        notificationService.sendFictiveInvoice(client, saved);

        return ReservationResponse.fromEntity(saved);
    }

    @Transactional
    public ReservationResponse approveReservation(Long reservationId, User admin) {
        Reservation reservation = getReservationOrThrow(reservationId);
        reservation.setStatus(Reservation.Status.APPROVED);
        Reservation saved = reservationRepository.save(reservation);

        logHistory(saved, ReservationHistory.Action.APPROVED, admin);
        notificationService.sendApprovalNotification(saved.getClient(), saved);

        return ReservationResponse.fromEntity(saved);
    }

    @Transactional
    public ReservationResponse rejectReservation(Long reservationId, User admin) {
        Reservation reservation = getReservationOrThrow(reservationId);
        reservation.setStatus(Reservation.Status.REJECTED);
        Reservation saved = reservationRepository.save(reservation);

        logHistory(saved, ReservationHistory.Action.REJECTED, admin);
        notificationService.sendRejectionNotification(saved.getClient(), saved);

        return ReservationResponse.fromEntity(saved);
    }

    @Transactional
    public void cancelReservation(Long reservationId, String clientEmail) {
        Reservation reservation = getReservationOrThrow(reservationId);

        if (!reservation.getClient().getEmail().equals(clientEmail)) {
            throw new IllegalStateException("You can cancel your own reservations");
        }

        reservation.setStatus(Reservation.Status.CANCELLED);
        Reservation saved = reservationRepository.save(reservation);

        logHistory(saved, ReservationHistory.Action.CANCELLED, reservation.getClient());
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(String clientEmail) {
        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return reservationRepository.findByClientId(client.getId()).stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getPendingReservations() {
        return reservationRepository.findByStatus(Reservation.Status.PENDING).stream()
                .map(ReservationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationHistoryResponse> getHistory(Long reservationId) {
        return historyRepository.findByReservationIdOrderByActionTimeAsc(reservationId).stream()
                .map(ReservationHistoryResponse::fromEntity)
                .toList();
    }

    private Reservation getReservationOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
    }

    private void logHistory(Reservation reservation, ReservationHistory.Action action, User performedBy) {
        ReservationHistory history = new ReservationHistory();
        history.setReservation(reservation);
        history.setAction(action);
        history.setPerformedBy(performedBy);
        historyRepository.save(history);
    }
}
