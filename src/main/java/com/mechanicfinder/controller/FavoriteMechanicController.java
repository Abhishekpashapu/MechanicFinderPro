package com.mechanicfinder.controller;

import com.mechanicfinder.dto.FavoriteMechanicDto;
import com.mechanicfinder.service.FavoriteMechanicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profile/favorites")
@RequiredArgsConstructor
@Tag(name = "Favorite Mechanics", description = "Manage user's favorite mechanics")
public class FavoriteMechanicController {

    private final FavoriteMechanicService favoriteService;

    @GetMapping
    @Operation(summary = "Get user's favorite mechanics")
    public ResponseEntity<List<FavoriteMechanicDto>> getFavorites(Principal principal) {
        return ResponseEntity.ok(favoriteService.getUserFavorites(principal.getName()));
    }

    @GetMapping("/{mechanicId}/status")
    @Operation(summary = "Check if mechanic is favorited")
    public ResponseEntity<Map<String, Object>> getFavoriteStatus(
            Principal principal,
            @PathVariable Long mechanicId) {
        return ResponseEntity.ok(favoriteService.getFavoriteStatus(principal.getName(), mechanicId));
    }

    @PostMapping("/{mechanicId}")
    @Operation(summary = "Add mechanic to favorites")
    public ResponseEntity<FavoriteMechanicDto> addFavorite(
            Principal principal,
            @PathVariable Long mechanicId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.addFavorite(principal.getName(), mechanicId));
    }

    @DeleteMapping("/{mechanicId}")
    @Operation(summary = "Remove mechanic from favorites")
    public ResponseEntity<Void> removeFavorite(Principal principal, @PathVariable Long mechanicId) {
        favoriteService.removeFavorite(principal.getName(), mechanicId);
        return ResponseEntity.noContent().build();
    }
}
