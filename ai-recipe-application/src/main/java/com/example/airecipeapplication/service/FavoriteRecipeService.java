package com.example.airecipeapplication.service;

import com.example.airecipeapplication.dto.FavoriteRecipe;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class FavoriteRecipeService {
    private final List<FavoriteRecipe> favoriteList = new ArrayList<>();

    public FavoriteRecipe addToFavorites(String ingredients, String recipe, String memo) {
        String id = UUID.randomUUID().toString();
        FavoriteRecipe favorite = new FavoriteRecipe(id, ingredients, recipe, memo, LocalDateTime.now());
        favoriteList.add(0, favorite);
        return favorite;
    }

    public boolean updateFavorite(String id, String memo) {
        FavoriteRecipe favorite = getFavoriteById(id);
        if (favorite != null) {
            favorite.setMemo(memo);
            favorite.setUpdatedAt(LocalDateTime.now());
            return true;
        }
        return false;
    }

    public List<FavoriteRecipe> getAllFavorites() {
        return new ArrayList<>(favoriteList);
    }

    public boolean deleteFavorite(String id) {
        return favoriteList.removeIf(fav -> fav.getId().equals(id));
    }

    public FavoriteRecipe getFavoriteById(String id) {
        return favoriteList.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}

