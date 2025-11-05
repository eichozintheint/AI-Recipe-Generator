package com.example.airecipeapplication.exception;

// AI応答失敗に利用するカスタム例外
public class RecipeGenerationException extends RuntimeException {
	public RecipeGenerationException(String message) {
		super(message);
	}
}
