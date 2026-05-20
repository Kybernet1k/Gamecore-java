package com.vladb.gamecore_app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupportRequest(
        @NotBlank(message = "Email cannot be empty")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Reason cannot be empty")
        @Size(min = 3, max = 100, message = "Reason must be between 3 and 100 characters")
        String reason,

        @NotBlank(message = "Description cannot be empty")
        @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters")
        String description
) {}