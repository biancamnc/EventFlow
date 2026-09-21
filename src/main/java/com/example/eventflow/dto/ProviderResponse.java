package com.example.eventflow.dto;

import com.example.eventflow.model.Provider;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ProviderResponse {

    private Long id;
    private String providerName;
    private String categoryName;
    private String photoUrl;
    private String contactInfo;
    private String description;

    public static ProviderResponse fromEntity(Provider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getUser().getName(),
                provider.getCategory().getName(),
                provider.getPhotoUrl(),
                provider.getContactInfo(),
                provider.getDescription()
        );
    }
}
