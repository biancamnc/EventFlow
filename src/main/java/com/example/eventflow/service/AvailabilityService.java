package com.example.eventflow.service;

import com.example.eventflow.dto.AvailabilityRequest;
import com.example.eventflow.dto.AvailabilityResponse;
import com.example.eventflow.exception.ResourceNotFoundException;
import com.example.eventflow.model.Availability;
import com.example.eventflow.model.Provider;
import com.example.eventflow.model.User;
import com.example.eventflow.repository.AvailabilityRepository;
import com.example.eventflow.repository.ProviderRepository;
import com.example.eventflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;

    public AvailabilityService(AvailabilityRepository availabilityRepository,
                               ProviderRepository providerRepository,
                               UserRepository userRepository) {
        this.availabilityRepository = availabilityRepository;
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
    }

    public AvailabilityResponse setAvailability(String userEmail, AvailabilityRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != User.Role.PROVIDER) {
            throw new IllegalStateException("Just providers can set their own calendar");
        }

        Provider provider = providerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("You don't have a provider profile created"));

        Availability availability = availabilityRepository
                .findByProviderIdAndDate(provider.getId(), request.getDate())
                .orElse(new Availability());

        availability.setProvider(provider);
        availability.setDate(request.getDate());
        availability.setStatus(request.getStatus());

        Availability saved = availabilityRepository.save(availability);
        return AvailabilityResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getAvailabilityForProvider(Long providerId) {
        return availabilityRepository.findByProviderId(providerId).stream()
                .map(AvailabilityResponse::fromEntity)
                .toList();
    }

    public Availability.Status getStatusForDate(Long providerId, LocalDate date) {
        return availabilityRepository.findByProviderIdAndDate(providerId, date)
                .map(Availability::getStatus)
                .orElse(Availability.Status.AVAILABLE);
    }
}
