package com.example.eventflow.service;

import com.example.eventflow.dto.ProviderCreateRequest;
import com.example.eventflow.dto.ProviderResponse;
import com.example.eventflow.exception.ResourceNotFoundException;
import com.example.eventflow.model.Category;
import com.example.eventflow.model.Provider;
import com.example.eventflow.model.User;
import com.example.eventflow.repository.CategoryRepository;
import com.example.eventflow.repository.ProviderRepository;
import com.example.eventflow.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public ProviderService(ProviderRepository providerRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository) {
        this.providerRepository = providerRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // userEmail vine din tokenul JWT (vezi AuthController - acolo am pus
    // emailul ca "subject" al tokenului). Așa ne asigurăm că un provider
    // își creează profilul DOAR pentru propriul cont, nu pentru altcineva.
    public ProviderResponse createProvider(String userEmail, ProviderCreateRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Userul nu a fost găsit."));

        // Regulă de business: doar userii cu rolul PROVIDER pot avea profil de provider.
        if (user.getRole() != User.Role.PROVIDER) {
            throw new IllegalStateException("Doar userii cu rolul PROVIDER pot crea un profil de provider.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria nu a fost găsită."));

        Provider provider = new Provider();
        provider.setUser(user);
        provider.setCategory(category);
        provider.setPhotoUrl(request.getPhotoUrl());
        provider.setContactInfo(request.getContactInfo());
        provider.setDescription(request.getDescription());

        Provider saved = providerRepository.save(provider);
        return ProviderResponse.fromEntity(saved);
    }

    // @Transactional: ține sesiunea Hibernate deschisă cât timp mapăm
    // entitățile în DTO-uri, ca provider.getUser() și provider.getCategory()
    // (relații LAZY) să poată fi încărcate fără eroare.
    @Transactional(readOnly = true)
    public List<ProviderResponse> getProvidersByCategory(Long categoryId) {
        return providerRepository.findByCategoryId(categoryId).stream()
                .map(ProviderResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProviderResponse getProviderById(Long id) {
        Provider provider = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Providerul nu a fost găsit."));
        return ProviderResponse.fromEntity(provider);
    }
}