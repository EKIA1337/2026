package com.pcstore.controller;

import com.pcstore.dto.ApiResponse;
import com.pcstore.entity.Favorite;
import com.pcstore.entity.User;
import com.pcstore.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Favorite>>> getFavorites(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success(favoriteService.getFavorites(user.getId())));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<Favorite>> addFavorite(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {
        Favorite favorite = favoriteService.addFavorite(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Added to favorites", favorite));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {
        favoriteService.removeFavorite(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success("Removed from favorites", null));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> checkFavorite(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {
        boolean isFav = favoriteService.isFavorite(user.getId(), productId);
        return ResponseEntity.ok(ApiResponse.success(Map.of("isFavorite", isFav)));
    }
}
