package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreService {
    private final GenreRepository genreRepository;

    @Cacheable("genres")
    public List<Genre> getAllGenres() {
        log.info("Getting all genres");
        return genreRepository.findAll();
    }

    @Cacheable(value = "genre", key = "#id")
    public Genre getGenreById(Integer id) {
        log.info("Getting genre by id: {}", id);
        return genreRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Genre not found with id: {}", id);
                    return new RuntimeException("Genre not found");
                });
    }

    @CacheEvict(value = "genres", allEntries = true)
    public Genre createGenre(Genre genre) {
        log.info("Creating genre: {}", genre.getGenreName());
        if (genreRepository.existsByGenreName(genre.getGenreName())) {
            log.error("Genre already exists: {}", genre.getGenreName());
            throw new RuntimeException("Genre already exists");
        }
        return genreRepository.save(genre);
    }

    @CacheEvict(value = "genres", allEntries = true)
    public void deleteGenreById(Integer id) {
        log.info("Deleting genre with id: {}", id);
        if (!genreRepository.existsById(id)) {
            log.error("Genre not found with id: {}", id);
            throw new RuntimeException("Genre not found");
        }
        genreRepository.deleteById(id);
    }

    @CacheEvict(value = "genres", allEntries = true)
    public Genre updateGenre(Genre genre) {
        log.info("Updating genre with id: {}", genre.getGenreId());
        if (!genreRepository.existsById(genre.getGenreId())) {
            log.error("Genre not found with id: {}", genre.getGenreId());
            throw new RuntimeException("Genre not found");
        }
        return genreRepository.save(genre);
    }
}
