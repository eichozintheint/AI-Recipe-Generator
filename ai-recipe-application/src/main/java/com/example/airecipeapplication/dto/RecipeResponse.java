package com.example.airecipeapplication.dto;

public class RecipeResponse {
    private String recipe;  // use this for both success and error
    private boolean success;

    // Default constructor
    public RecipeResponse() {}

    // Success / Error constructor
    public RecipeResponse(String recipe, boolean success) {
        this.recipe = recipe;
        this.success = success;
    }

    public String getRecipe() { return recipe; }
    public void setRecipe(String recipe) { this.recipe = recipe; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
}
