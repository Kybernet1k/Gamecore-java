package com.vladb.gamecore_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequest(
        @NotBlank(message = "Genre name cannot be empty")
        @Size(min = 2, max = 50, message = "Genre name must be between 2 and 50 characters")
        String genreName
) {}