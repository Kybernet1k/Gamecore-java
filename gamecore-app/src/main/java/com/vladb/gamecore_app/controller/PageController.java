package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.service.GameService;
import com.vladb.gamecore_app.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class PageController {
    private final GameService gameService;
    private final GenreService genreService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("games", gameService.getAllGames(null, null, null, null, null));
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/games")
    public String catalog(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer genreId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "name_asc") String sortOrder,
            Model model) {

        List<Game> games = gameService.getAllGames(search, genreId, minPrice, maxPrice, sortOrder);

        model.addAttribute("games", games);
        model.addAttribute("genres", genreService.getAllGenres());

        model.addAttribute("searchString", search);
        model.addAttribute("selectedGenreId", genreId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortOrder", sortOrder);

        return "catalog";
    }

    @GetMapping("/cart")
    public String cart() {
        return "cart";
    }

    @GetMapping("/payment")
    public String payment() {
        return "payment";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String profileEdit() {
        return "profile-edit";
    }

    @GetMapping("/history")
    public String history() {
        return "history";
    }

    @GetMapping("/purchase-success")
    public String purchaseSuccess() {
        return "purchase-success";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contacts")
    public String contacts() {
        return "contacts";
    }

    @GetMapping("/games/{id}")
    public String gameDetails(@PathVariable Integer id, Model model) {
        model.addAttribute("game", gameService.getGameById(id));
        return "game";
    }

    @GetMapping("/admin/genres")
    public String adminGenres() {
        return "admin-genres";
    }

    @GetMapping("/admin/games")
    public String adminGames() {
        return "admin-games";
    }

    @GetMapping("/admin/keys")
    public String adminKeys() {
        return "admin-keys";
    }

    @GetMapping("/support")
    public String supportPage() {
        return "support";
    }
}
