package com.example.eventflow.service;

import com.example.eventflow.dto.RegisterRequest;
import com.example.eventflow.dto.UserResponse;
import com.example.eventflow.exception.EmailException;
import com.example.eventflow.exception.InvalidCredentialsException;
import com.example.eventflow.model.User;
import com.example.eventflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailException("An account already exists with this email");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());

        User saved = userRepository.save(user);
        return UserResponse.fromEntity(saved);
    }

    public User authenticate(String email, String rawPassword){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Email or password incorrect"));

        if(!passwordEncoder.matches(rawPassword, user.getPasswordHash())){
            throw new InvalidCredentialsException("Email or password incorrect");
        }

        return user;
    }
}
