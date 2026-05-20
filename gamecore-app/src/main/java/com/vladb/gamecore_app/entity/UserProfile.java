package com.vladb.gamecore_app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
public class UserProfile implements Serializable {
    @Id
    private Integer userId;

    @Column
    private String avatarPath;

    @Column(length = 500)
    private String description;

    @Column
    private LocalDateTime registrationDate;

    @JsonIgnore
    @OneToOne
    @MapsId
    @JoinColumn(name = "userId")
    private User user;
}