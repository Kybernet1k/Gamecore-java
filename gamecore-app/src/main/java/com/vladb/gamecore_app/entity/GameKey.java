package com.vladb.gamecore_app.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Entity
@Table(name = "game_keys")
@Data
@NoArgsConstructor
public class GameKey implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String keyValue;

    @Column(nullable = false)
    private Boolean isUsed;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "gameId", nullable = false)
    @JsonIgnoreProperties("gameKeys")
    private Game game;
}