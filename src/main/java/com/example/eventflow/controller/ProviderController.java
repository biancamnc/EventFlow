package com.example.eventflow.controller;

import com.example.eventflow.dto.ProviderCreateRequest;
import com.example.eventflow.dto.ProviderResponse;
import com.example.eventflow.model.User;
import com.example.eventflow.service.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    public ResponseEntity<ProviderResponse> createProvider(
            @Valid @RequestBody ProviderCreateRequest request,
            Authentication authentication) {

        User currentUser = (User) authentication.getPrincipal();
        ProviderResponse response = providerService.createProvider(currentUser.getEmail(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProviderResponse>> getByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(providerService.getProvidersByCategory(categoryId));
    }

    @GetMapping("{id}")
    public ResponseEntity<ProviderResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(providerService.getProviderById(id));
    }
}
