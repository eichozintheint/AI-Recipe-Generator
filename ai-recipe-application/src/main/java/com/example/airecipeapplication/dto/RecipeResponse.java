package com.example.airecipeapplication.dto;

public class RecipeResponse {
	private String recipe;
	private boolean success;
	private String errorMessage;
	
	// レシピ生成が成功した場合に使用するコンストラクタ
	public RecipeResponse(String recipe) {
		this.recipe = recipe;
		this.success = true;
	}
	
	// レシピ生成が失敗した場合などに使用するコンストラクタ
	public RecipeResponse(String errorMessage, boolean success) {
		this.errorMessage = errorMessage;
		this.success = success;
	}
	
	// ゲッターとセッター
	public String getRecipe() {
		return this.recipe;
	}
	
	public void setRecipe(String recipe) {
		this.recipe = recipe;
	}
	
	public boolean getSuccess() {
		return this.success;
	}
	
	public void setSuccess(boolean success) {
		this.success = success;
	}
	
	public String getErrorMessage() {
		return errorMessage;
	}
	
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}
}
