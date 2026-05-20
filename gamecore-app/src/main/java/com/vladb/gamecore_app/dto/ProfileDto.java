package com.vladb.gamecore_app.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ProfileDto {
    private String userName;
    private String email;
    private String avatarPath;
    private String description;
    LocalDateTime registrationDate;
}