package com.example.eventflow.controller;

import com.example.eventflow.dto.AvailabilityRequest;
import com.example.eventflow.dto.AvailabilityResponse;
import com.example.eventflow.model.User;
import com.example.eventflow.service.AvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PutMapping
    public ResponseEntity<AvailabilityResponse> setAvailability(
            @Valid @RequestBody AvailabilityRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();
        AvailabilityResponse response = availabilityService.setAvailability(currentUser.getEmail(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<AvailabilityResponse>> getForProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(availabilityService.getAvailabilityForProvider(providerId));
    }
}
