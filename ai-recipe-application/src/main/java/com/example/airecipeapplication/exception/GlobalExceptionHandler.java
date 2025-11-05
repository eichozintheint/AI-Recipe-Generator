package com.example.airecipeapplication.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.airecipeapplication.dto.RecipeResponse;

//グローバル例外ハンドラー
@ControllerAdvice
public class GlobalExceptionHandler {
	// 空の入力または長すぎる入力の処理
    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<RecipeResponse> handleInvalidInputException(InvalidInputException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new RecipeResponse(e.getMessage(), false));
    }
    
    // AI生成の失敗の処理
    @ExceptionHandler(RecipeGenerationException.class)
    public ResponseEntity<RecipeResponse> handleRecipeGenerationException(RecipeGenerationException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new RecipeResponse("レシピ生成に失敗しました: " + e.getMessage(), false));
    }
    
    // 予期しないエラーの総合的な対処法
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RecipeResponse> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new RecipeResponse("予期しないエラーが発生しました", false));
    }
}
