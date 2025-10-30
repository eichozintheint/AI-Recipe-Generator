package com.example.airecipeapplication.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import dev.langchain4j.model.chat.ChatLanguageModel;

@Service
public class RecipeService {
	@Autowired
	private ChatLanguageModel chatModel;
	
	public String generateRecipe(String ingredients) {
        String prompt = createRecipePrompt(ingredients);
        return chatModel.generate(prompt);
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
