package com.example.airecipeapplication.dto;

public class RecipeRequest {
	private String ingredients;
	
	// デフォルトコンストラクタ
	public RecipeRequest() {}
	
	// 引数付きコンストラクタ
	public RecipeRequest(String ingredients) {
		this.ingredients = ingredients;
	}
	
	// ゲッターとセッター
	public String getIngredients() {
		return ingredients;
	}
	
	public void setIngredients(String ingredients) {
		this.ingredients = ingredients;
	}
}
