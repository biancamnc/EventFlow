package com.example.eventflow.service;

import com.example.eventflow.model.Notification;
import com.example.eventflow.model.Reservation;
import com.example.eventflow.model.User;
import com.example.eventflow.dto.NotificationResponse;
import com.example.eventflow.exception.ResourceNotFoundException;
import com.example.eventflow.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void sendFictiveInvoice(User client, Reservation reservation) {
        String message = String.format(
                "Reservation registered for %s. Payment: %.2f RON (confirmation after approving)",
                reservation.getEventDate(), 500.0);

        save(client, Notification.Type.FICTIVE_INVOICE, message);
    }

    public void sendApprovalNotification(User client, Reservation reservation) {
        String message = String.format(
                "Your reservation for %s was approved. You will receive a confirmation email.",
                reservation.getEventDate());

        save(client, Notification.Type.RESERVATION_APPROVED, message);
    }

    public void sendRejectionNotification(User client, Reservation reservation) {
        String message = String.format(
                "Your reservation for %s was rejected.", reservation.getEventDate());

        save(client, Notification.Type.RESERVATION_REJECTED, message);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationResponse::fromEntity)
                .toList();
    }

    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You cannot modify other people notifications");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private void save(User user, Notification.Type type, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}
