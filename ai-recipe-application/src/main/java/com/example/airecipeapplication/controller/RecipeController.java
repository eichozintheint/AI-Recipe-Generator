package com.example.airecipeapplication.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.airecipeapplication.dto.RecipeRequest;
import com.example.airecipeapplication.dto.RecipeResponse;
import com.example.airecipeapplication.service.RecipeService;

@RestController
@RequestMapping("/api/recipe")
@CrossOrigin(origins = "*")
public class RecipeController {
	@Autowired
	private RecipeService recipeService;
	
	@PostMapping(
			value = "/generate",
			consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<RecipeResponse> generateRecipe(@RequestBody RecipeRequest request) {
        try {
            if (request.getIngredients() == null || request.getIngredients().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new RecipeResponse("使用する材料を入力してください", false));
            }

            String recipe = recipeService.generateRecipe(request.getIngredients());
            return ResponseEntity.ok(new RecipeResponse(recipe));

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new RecipeResponse("レシピ生成中にエラーが発生しました", false));
        }
    }
}
