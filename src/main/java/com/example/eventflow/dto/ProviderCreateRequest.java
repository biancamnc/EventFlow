package com.example.eventflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProviderCreateRequest {

    @NotNull(message = "The category is mandatory")
    private long categoryId;

    private String photoUrl;
    private String contactInfo;
    private String description;
}
