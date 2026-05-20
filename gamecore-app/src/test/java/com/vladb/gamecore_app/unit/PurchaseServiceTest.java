package com.vladb.gamecore_app.unit;

import com.vladb.gamecore_app.entity.*;
import com.vladb.gamecore_app.repository.*;
import com.vladb.gamecore_app.service.EmailService;
import com.vladb.gamecore_app.service.PurchaseService;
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
class PurchaseServiceTest {

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private GameRepository gameRepository;

    @Mock
    private GameKeyRepository gameKeyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PurchaseService purchaseService;

    private User testUser;
    private Game testGame;
    private GameKey testKey;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1);
        testUser.setUserName("testuser");
        testUser.setEmail("test@test.com");

        Genre genre = new Genre();
        genre.setGenreId(1);
        genre.setGenreName("Action");

        testGame = new Game();
        testGame.setGameId(1);
        testGame.setGameName("Test Game");
        testGame.setPrice(new BigDecimal("499.00"));
        testGame.setGenre(genre);

        testKey = new GameKey();
        testKey.setId(1);
        testKey.setKeyValue("TEST-KEY-1234");
        testKey.setIsUsed(false);
        testKey.setGame(testGame);
    }

    @Test
    void getHistory_Success() {
        Purchase purchase = new Purchase();
        purchase.setPurchaseId(1);
        purchase.setUser(testUser);
        purchase.setGame(testGame);
        purchase.setGameKey("TEST-KEY-1234");
        purchase.setPurchasePrice(new BigDecimal("499.00"));

        when(purchaseRepository.findByUser_UserIdOrderByPurchaseDateDesc(1))
                .thenReturn(List.of(purchase));

        List<Purchase> result = purchaseService.getHistory(1);

        assertEquals(1, result.size());
        assertEquals("TEST-KEY-1234", result.get(0).getGameKey());
        verify(purchaseRepository).findByUser_UserIdOrderByPurchaseDateDesc(1);
    }

    @Test
    void getHistory_Empty() {
        when(purchaseRepository.findByUser_UserIdOrderByPurchaseDateDesc(1))
                .thenReturn(List.of());

        List<Purchase> result = purchaseService.getHistory(1);

        assertTrue(result.isEmpty());
    }

    @Test
    void buySingle_Success() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));
        when(gameKeyRepository.findByGame_GameIdAndIsUsedFalse(1))
                .thenReturn(List.of(testKey));
        when(purchaseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(gameKeyRepository.save(any())).thenReturn(testKey);
        doNothing().when(emailService).sendGameKeys(any(), any(), any());

        Purchase result = purchaseService.buySingle(1, 1);

        assertNotNull(result);
        assertEquals("TEST-KEY-1234", result.getGameKey());
        assertEquals(new BigDecimal("499.00"), result.getPurchasePrice());
        verify(purchaseRepository).save(any());
        verify(gameKeyRepository).save(any());
    }

    @Test
    void buySingle_UserNotFound_ThrowsException() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> purchaseService.buySingle(99, 1));
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void buySingle_GameNotFound_ThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(gameRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> purchaseService.buySingle(1, 99));
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void buySingle_NoKeys_ThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));
        when(gameKeyRepository.findByGame_GameIdAndIsUsedFalse(1))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> purchaseService.buySingle(1, 1));
        verify(purchaseRepository, never()).save(any());
    }

    @Test
    void buyCart_Success() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));
        when(gameKeyRepository.findByGame_GameIdAndIsUsedFalse(1))
                .thenReturn(List.of(testKey));
        when(purchaseRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(gameKeyRepository.save(any())).thenReturn(testKey);
        doNothing().when(emailService).sendGameKeys(any(), any(), any());

        List<Purchase> result = purchaseService.buyCart(1, List.of(1));

        assertEquals(1, result.size());
        assertEquals("TEST-KEY-1234", result.get(0).getGameKey());
    }

    @Test
    void buyCart_OneGameNoKeys_ThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(gameRepository.findById(1)).thenReturn(Optional.of(testGame));
        when(gameKeyRepository.findByGame_GameIdAndIsUsedFalse(1))
                .thenReturn(List.of());

        assertThrows(RuntimeException.class,
                () -> purchaseService.buyCart(1, List.of(1)));
    }
}
