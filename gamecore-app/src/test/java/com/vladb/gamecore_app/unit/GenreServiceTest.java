package com.vladb.gamecore_app.unit;

import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.repository.GenreRepository;
import com.vladb.gamecore_app.service.GenreService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenreServiceTest {

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GenreService genreService;

    @Test
    void getAllGenres_Success() {
        Genre genre = new Genre();
        genre.setGenreName("Action");

        when(genreRepository.findAll()).thenReturn(List.of(genre));

        List<Genre> result = genreService.getAllGenres();

        assertEquals(1, result.size());
        assertEquals("Action", result.get(0).getGenreName());
        verify(genreRepository).findAll();
    }

    @Test
    void getGenreById_Success() {
        Genre genre = new Genre();
        genre.setGenreId(1);
        genre.setGenreName("Action");

        when(genreRepository.findById(1)).thenReturn(Optional.of(genre));

        Genre result = genreService.getGenreById(1);

        assertEquals("Action", result.getGenreName());
        verify(genreRepository).findById(1);
    }

    @Test
    void getGenreById_NotFound_ThrowsException() {
        when(genreRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> genreService.getGenreById(99));
    }

    @Test
    void createGenre_Success() {
        Genre genre = new Genre();
        genre.setGenreName("RPG");

        when(genreRepository.existsByGenreName("RPG")).thenReturn(false);
        when(genreRepository.save(genre)).thenReturn(genre);

        Genre result = genreService.createGenre(genre);

        assertEquals("RPG", result.getGenreName());
        verify(genreRepository).save(genre);
    }

    @Test
    void createGenre_AlreadyExists_ThrowsException() {
        Genre genre = new Genre();
        genre.setGenreName("Action");

        when(genreRepository.existsByGenreName("Action")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> genreService.createGenre(genre));
        verify(genreRepository, never()).save(any());
    }

    @Test
    void updateGenre_Success() {
        Genre genre = new Genre();
        genre.setGenreId(1);
        genre.setGenreName("NewName");

        when(genreRepository.existsById(1)).thenReturn(true);
        when(genreRepository.existsByGenreName("NewName")).thenReturn(false);
        when(genreRepository.save(genre)).thenReturn(genre);

        Genre result = genreService.updateGenre(genre);

        assertEquals("NewName", result.getGenreName());
        verify(genreRepository).save(genre);
    }

    @Test
    void updateGenre_NotFound_ThrowsException() {
        Genre genre = new Genre();
        genre.setGenreId(99);
        genre.setGenreName("Action");

        when(genreRepository.existsById(99)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> genreService.updateGenre(genre));
        verify(genreRepository, never()).save(any());
    }

    @Test
    void deleteGenreById_Success() {
        when(genreRepository.existsById(1)).thenReturn(true);

        genreService.deleteGenreById(1);

        verify(genreRepository).deleteById(1);
    }

    @Test
    void deleteGenreById_NotFound_ThrowsException() {
        when(genreRepository.existsById(99)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> genreService.deleteGenreById(99));
        verify(genreRepository, never()).deleteById(any());
    }
}