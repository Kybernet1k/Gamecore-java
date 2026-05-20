package com.vladb.gamecore_app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record GameRequest(
        @NotBlank(message = "Game name cannot be empty")
        @Size(min = 2, max = 150, message = "Game name must be between 2 and 150 characters")
        String gameName,

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        String description,

        @NotNull(message = "Price cannot be null")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        BigDecimal price,

        String gameImage,

        @NotNull(message = "Genre ID cannot be null")
        Integer genreId
) {}