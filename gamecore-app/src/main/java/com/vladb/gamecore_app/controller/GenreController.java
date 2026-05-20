package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.dto.GenreRequest;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.service.GenreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/genres")
@RequiredArgsConstructor
@Tag(name = "Genres", description = "Game genres control")
public class GenreController {
    private final GenreService genreService;

    @Operation(summary = "Get all genres")
    @GetMapping
    public List<Genre> getAll() {
        return genreService.getAllGenres();
    }

    @Operation(summary = "Get genre by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Genre found"),
            @ApiResponse(responseCode = "404", description = "Genre not found")
    })
    @GetMapping("/{id}")
    public Genre getById(@PathVariable Integer id) {
        return genreService.getGenreById(id);
    }

    @Operation(summary = "Create genre", description = "Available for Manager and Admin only")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Genre created"),
            @ApiResponse(responseCode = "400", description = "Genre already exists"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })

    @PostMapping
    public Genre create(@Valid @RequestBody GenreRequest request) {
        Genre genre = new Genre();
        genre.setGenreName(request.genreName());
        return genreService.createGenre(genre);
    }

    @Operation(summary = "Update genre", description = "Available for Manager and Admin only")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Genre updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Genre not found")
    })
    @PutMapping("/{id}")
    public Genre update(@Valid @PathVariable Integer id, @RequestBody GenreRequest request) {
        Genre genre = new Genre();
        genre.setGenreId(id);
        genre.setGenreName(request.genreName());
        return genreService.updateGenre(genre);
    }
    @Operation(summary = "Delete genre", description = "Available for Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Genre deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Genre not found")
    })
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        genreService.deleteGenreById(id);
    }
}
