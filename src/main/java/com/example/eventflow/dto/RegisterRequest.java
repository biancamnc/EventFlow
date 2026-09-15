package com.example.eventflow.dto;

import com.example.eventflow.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "The name is mandatory")
    private String name;

    @NotBlank(message = "The email is mandatory")
    @Email(message = "The email is invalid")
    private String email;

    @NotBlank(message = "The password is mandatory")
    private String password;

    private String phone;

    @NotNull(message = "The role is mandatory")
    private User.Role role;
}
