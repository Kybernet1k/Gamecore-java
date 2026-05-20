package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.dto.EmailMessage;
import com.vladb.gamecore_app.dto.GameKeyInfo;
import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.GameKey;
import com.vladb.gamecore_app.entity.Purchase;
import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.messaging.EmailProducer;
import com.vladb.gamecore_app.repository.GameKeyRepository;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.PurchaseRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final GameRepository gameRepository;
    private final GameKeyRepository gameKeyRepository;
    private final UserRepository userRepository;
    private final EmailProducer emailProducer;

    public List<Purchase> getHistory(Integer userId) {
        log.info("Getting purchase history for user id: {}", userId);
        List<Purchase> history = purchaseRepository.findByUser_UserIdOrderByPurchaseDateDesc(userId);
        log.info("Found {} purchases for user id: {}", history.size(), userId);
        return history;
    }

    @Transactional
    public Purchase buySingle(Integer userId, Integer gameId) {
        log.info("User {} is buying game {}", userId, gameId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id: {}", userId);
                    return new RuntimeException("User not found");
                });
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> {
                    log.error("Game not found with id: {}", gameId);
                    return new RuntimeException("Game not found");
                });

        Purchase purchase = createPurchase(user, game);
        log.info("Purchase created with id: {} for user: {}", purchase.getPurchaseId(), userId);

        try {
            emailProducer.sendEmailMessage(new EmailMessage(
                    user.getEmail(),
                    user.getUserName(),
                    List.of(new GameKeyInfo(game.getGameName(), purchase.getGameKey())),
                    "purchase"
            ));
            log.info("Game key email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Email sending failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        return purchase;
    }

    @Transactional
    public List<Purchase> buyCart(Integer userId, List<Integer> gameIds) {
        log.info("User {} is buying cart with {} games", userId, gameIds.size());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id: {}", userId);
                    return new RuntimeException("User not found");
                });

        List<Purchase> purchases = new ArrayList<>();
        List<GameKeyInfo> keys = new ArrayList<>();

        for (Integer gameId : gameIds) {
            Game game = gameRepository.findById(gameId)
                    .orElseThrow(() -> {
                        log.error("Game not found with id: {}", gameId);
                        return new RuntimeException("Game not found");
                    });

            Purchase purchase = createPurchase(user, game);
            purchases.add(purchase);
            keys.add(new GameKeyInfo(game.getGameName(), purchase.getGameKey()));
            log.info("Purchase created for game: {}", game.getGameName());
        }

        try {
            emailProducer.sendEmailMessage(new EmailMessage(
                    user.getEmail(),
                    user.getUserName(),
                    keys,
                    "purchase"
            ));
            log.info("Cart keys email sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Email sending failed for user {}: {}", user.getEmail(), e.getMessage());
        }

        log.info("Cart purchase completed: {} games for user {}", purchases.size(), userId);
        return purchases;
    }

    private Purchase createPurchase(User user, Game game) {
        log.info("Creating purchase for user: {} game: {}", user.getUserId(), game.getGameId());
        GameKey key = getAvailableKey(game.getGameId());

        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setGame(game);
        purchase.setGameKey(key.getKeyValue());
        purchase.setPurchaseDate(LocalDateTime.now(ZoneId.of("Europe/Kyiv")));
        purchase.setPurchasePrice(game.getPrice());

        key.setIsUsed(true);
        gameKeyRepository.save(key);

        return purchaseRepository.save(purchase);
    }

    private GameKey getAvailableKey(Integer gameId) {
        return gameKeyRepository.findByGame_GameIdAndIsUsedFalse(gameId)
                .stream()
                .findFirst()
                .orElseThrow(() -> {
                    log.error("No available keys for game id: {}", gameId);
                    return new RuntimeException("Ключі для цієї гри закінчились!");
                });
    }
}

