package com.example.airecipeapplication.controller;

import com.example.airecipeapplication.dto.FavoriteRecipe;
import com.example.airecipeapplication.service.FavoriteRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteRecipeController {

    @Autowired
    private FavoriteRecipeService favoriteService;

    @PostMapping
    public ResponseEntity<FavoriteRecipe> addFavorite(@RequestBody Map<String, String> request) {
        String ingredients = request.get("ingredients");
        String recipe = request.get("recipe");
        String memo = request.getOrDefault("memo", "");

        FavoriteRecipe favorite = favoriteService.addToFavorites(ingredients, recipe, memo);
        return ResponseEntity.ok(favorite);
    }

    @GetMapping
    public ResponseEntity<List<FavoriteRecipe>> getAllFavorites() {
        return ResponseEntity.ok(favoriteService.getAllFavorites());
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateMemo(@PathVariable String id, @RequestBody Map<String, String> request) {
        String memo = request.get("memo");
        boolean updated = favoriteService.updateFavorite(id, memo);
        if (updated) {
            return ResponseEntity.ok("メモを更新しました。");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFavorite(@PathVariable String id) {
        boolean deleted = favoriteService.deleteFavorite(id);
        if (deleted) {
            return ResponseEntity.ok("お気に入りを削除しました。");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}

