package com.example.airecipeapplication.dto;

import java.time.LocalDateTime;

public class FavoriteRecipe {
    private String id;
    private String ingredients;
    private String recipe;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FavoriteRecipe() {}

    public FavoriteRecipe(String id, String ingredients, String recipe, String memo, LocalDateTime createdAt) {
        this.id = id;
        this.ingredients = ingredients;
        this.recipe = recipe;
        this.memo = memo;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public String getRecipe() { return recipe; }
    public void setRecipe(String recipe) { this.recipe = recipe; }

    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

