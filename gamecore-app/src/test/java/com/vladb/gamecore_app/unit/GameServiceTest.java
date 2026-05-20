package com.vladb.gamecore_app.unit;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.GenreRepository;
import com.vladb.gamecore_app.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GameService gameService;

    private Genre testGenre;
    private Game testGame;

    @BeforeEach
    void setUp() {
        testGenre = new Genre();
        testGenre.setGenreId(1);
        testGenre.setGenreName("Action");

        testGame = new Game();
        testGame.setGameId(1);
        testGame.setGameName("Test Game");
        testGame.setPrice(new BigDecimal("499.00"));
        testGame.setGenre(testGenre);
    }

    @Test
    void getAllGames_NoFilters_Success() {
        when(gameRepository.findWithFilters(null, null, null, null))
                .thenReturn(List.of(testGame));

        List<Game> result = gameService.getAllGames(null, null, null, null, null);

        assertEquals(1, result.size());
        assertEquals("Test Game", result.get(0).getGameName());
    }

    @Test
    void getAllGames_WithSearch_Success() {
        when(gameRepository.findWithFilters("Test", null, null, null))
                .thenReturn(List.of(testGame));

        List<Game> result = gameService.getAllGames("Test", null, null, null, null);

        assertEquals(1, result.size());
        assertEquals("Test Game", result.get(0).getGameName());
    }

    @Test
    void getAllGames_NoResults() {
        when(gameRepository.findWithFilters("NonExistent", null, null, null))
                .thenReturn(List.of());

        List<Game> result = gameService.getAllGames("NonExistent", null, null, null, null);

        assertTrue(result.isEmpty());
    }

    @Test
    void getGameById_Success() {
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));

        Game result = gameService.getGameById(1);

        assertEquals("Test Game", result.getGameName());
        verify(gameRepository).findById(1);
    }

    @Test
    void getGameById_NotFound_ThrowsException() {
        when(gameRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> gameService.getGameById(99));
    }

    @Test
    void createGame_Success() {
        when(genreRepository.findById(1)).thenReturn(Optional.of(testGenre));
        when(gameRepository.save(testGame)).thenReturn(testGame);

        Game result = gameService.createGame(testGame);

        assertEquals("Test Game", result.getGameName());
        verify(gameRepository).save(testGame);
    }

    @Test
    void createGame_GenreNotFound_ThrowsException() {
        when(genreRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> gameService.createGame(testGame));
        verify(gameRepository, never()).save(any());
    }

    @Test
    void updateGame_Success() {
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));
        when(genreRepository.findById(1)).thenReturn(Optional.of(testGenre));
        when(gameRepository.save(testGame)).thenReturn(testGame);

        Game result = gameService.updateGame(testGame);

        assertEquals("Test Game", result.getGameName());
        verify(gameRepository).save(testGame);
    }

    @Test
    void updateGame_NotFound_ThrowsException() {
        when(gameRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> gameService.updateGame(testGame));
        verify(gameRepository, never()).save(any());
    }

    @Test
    void deleteGame_Success() {
        when(gameRepository.existsById(1)).thenReturn(true);

        gameService.deleteGame(1);

        verify(gameRepository).deleteById(1);
    }

    @Test
    void deleteGame_NotFound_ThrowsException() {
        when(gameRepository.existsById(99)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> gameService.deleteGame(99));
        verify(gameRepository, never()).deleteById(any());
    }
}
