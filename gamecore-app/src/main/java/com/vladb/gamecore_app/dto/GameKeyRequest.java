package com.vladb.gamecore_app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GameKeyRequest(
    @NotBlank(message = "Key value cannot be empty")
    @Size(min = 3, max = 100, message = "Key must be between 3 and 100 characters")
    String keyValue,

    @NotNull(message = "Game ID cannot be null")
    Integer gameId){}

