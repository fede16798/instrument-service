package com.example.instrumentservice.api;

import com.example.instrumentservice.api.dto.InstrumentDto;
import com.example.instrumentservice.api.dto.ApiResponse;
import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controller exposing endpoints for managing a user's favorite instruments. Requires
 * authentication for all methods.
 */
@RestController
@RequestMapping("/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{symbol}")
    public ResponseEntity<Void> addFavorite(Principal principal, @PathVariable("symbol") @NotBlank String symbol) {
        favoriteService.addFavorite(principal.getName(), symbol);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{symbol}")
    public ResponseEntity<Void> removeFavorite(Principal principal, @PathVariable("symbol") @NotBlank String symbol) {
        favoriteService.removeFavorite(principal.getName(), symbol);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<InstrumentDto>> listFavorites(Principal principal) {
        Set<Instrument> favorites = favoriteService.listFavorites(principal.getName());
        List<InstrumentDto> dtoList = favorites.stream()
                .map(InstrumentDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ofList(dtoList));
    }
}