package com.example.airecipeapplication.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.airecipeapplication.exception.InvalidInputException;
import com.example.airecipeapplication.exception.RecipeGenerationException;

import dev.langchain4j.model.chat.ChatLanguageModel;

@Service
public class RecipeService {
	@Autowired
	private ChatLanguageModel chatModel;
	
	// 履歴サービスを追加
    @Autowired
    private RecipeHistoryService historyService;
	
	public String generateRecipe(String ingredients) {
		// 空入力チェック
		if(ingredients == null || ingredients.trim().isEmpty()) {
			throw new InvalidInputException("材料を入力してください");
		}
				
		// 入力が長すぎるチェック
		if(ingredients.length() > 500) {
			throw new InvalidInputException("材料の入力が長すぎます（500文字以内で入力してください)");
		}
		String prompt = createRecipePrompt(ingredients);
		String recipe = chatModel.generate(prompt);
		        
		// AI応答チェック
		if(recipe == null || recipe.trim().isEmpty()) {
		     throw new RecipeGenerationException("AIからの応答が空でした");
		}       
		
		// 履歴に保存
        try {
            historyService.saveRecipe(ingredients, recipe);
            System.out.println("レシピを履歴に保存しました");
        } catch (Exception e) {
            System.err.println("履歴保存に失敗しました: " + e.getMessage());
        }
        
        return recipe;
    }
	
	private String createRecipePrompt(String ingredients) {
	    return "あなたは経験豊富な料理研究家です。以下の材料を使って、家庭で簡単に作れる美味しい料理のレシピを日本語で提案してください。\n\n" +
	           "【使用する材料】\n" + ingredients + "\n\n" +
	           "出力は次の形式でお願いします：\n" +
	           "【料理名】\n" +
	           "【材料】（分量を含めて）\n" +
	           "【作り方】（手順をわかりやすく番号付きで）\n" +
	           "【調理時間】（おおよその目安）\n" +
	           "【ポイント】（美味しく作るコツやアドバイスがあれば）";
	}

}
