package com.vladb.gamecore_app.repository;

import com.vladb.gamecore_app.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Integer> {
    boolean existsByGenreName(String genreName);
}
