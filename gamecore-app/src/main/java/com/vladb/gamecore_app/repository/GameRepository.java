package com.vladb.gamecore_app.repository;

import com.vladb.gamecore_app.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface GameRepository extends JpaRepository<Game, Integer> {
    @Query(value = "SELECT * FROM games WHERE " +
            "(:search IS NULL OR LOWER(game_name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:genreId IS NULL OR genre_id = :genreId) AND " +
            "(:minPrice IS NULL OR price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR price <= :maxPrice)",
            nativeQuery = true)
    List<Game> findWithFilters(
            @Param("search") String search,
            @Param("genreId") Integer genreId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice
    );
}
